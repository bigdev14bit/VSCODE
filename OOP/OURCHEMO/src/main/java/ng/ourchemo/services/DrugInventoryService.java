package ng.ourchemo.services;

import ng.ourchemo.data.dto.AddStockRequest;
import ng.ourchemo.data.dto.CreateDrugRequest;
import ng.ourchemo.data.dto.DrugInventoryResponse;
import ng.ourchemo.data.mappers.DrugInventoryMapper;
import ng.ourchemo.data.models.Batch;
import ng.ourchemo.data.models.DispensedDrug;
import ng.ourchemo.data.models.DispensedDrugs;
import ng.ourchemo.data.models.Drug;
import ng.ourchemo.data.models.User;
import ng.ourchemo.data.repositories.BatchRepository;
import ng.ourchemo.data.repositories.DispensedDrugsRepository;
import ng.ourchemo.data.repositories.DrugRepository;
import ng.ourchemo.data.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class DrugInventoryService {

	private final DrugRepository drugRepository;
	private final BatchRepository batchRepository;
	private final DispensedDrugsRepository dispensedDrugsRepository;
	private final UserRepository userRepository;
	private final DrugInventoryMapper mapper;

	public DrugInventoryService(
		DrugRepository drugRepository,
		BatchRepository batchRepository,
		DispensedDrugsRepository dispensedDrugsRepository,
		UserRepository userRepository,
		DrugInventoryMapper mapper) {
		this.drugRepository = drugRepository;
		this.batchRepository = batchRepository;
		this.dispensedDrugsRepository = dispensedDrugsRepository;
		this.userRepository = userRepository;
		this.mapper = mapper;
	}

	@Transactional
	public DrugInventoryResponse createDrug(CreateDrugRequest request) {
		if (request == null || request.name() == null || request.name().isBlank()
				|| request.brand() == null || request.brand().isBlank() || request.sellingPrice() < 0) {
			throw new IllegalArgumentException("Drug name and brand are required and selling price cannot be negative");
		}

		String name = request.name().strip();
		String brand = request.brand().strip();
		if (drugRepository.findByNameAndBrand(name, brand).isPresent()) {
			throw new IllegalArgumentException("A drug with this name and brand already exists");
		}

		Drug drug = new Drug();
		drug.setName(name);
		drug.setBrand(brand);
		drug.setSellingPrice(request.sellingPrice());
		return mapper.toResponse(drugRepository.save(drug));
	}

	@Transactional(readOnly = true)
	public List<DrugInventoryResponse> getDrugCatalog() {
		return drugRepository.findAll().stream()
				.map(mapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public DrugInventoryResponse getDrugInventory(Integer drugId) {
		Drug drug = drugRepository.findById(drugId)
				.orElseThrow(() -> new DrugNotFoundException(drugId));
		return mapper.toResponse(drug);
	}

	@Transactional
	public DrugInventoryResponse addStock(Integer drugId, AddStockRequest request) {
		if (request == null || request.quantity() <= 0 || request.costPrice() < 0) {
			throw new IllegalArgumentException("Stock quantity must be positive and cost cannot be negative");
		}

		Drug drug = drugRepository.findById(drugId)
				.orElseThrow(() -> new DrugNotFoundException(drugId));
		Batch batch = mapper.toBatch(request);
		drug.addBatch(batch);
		drugRepository.save(drug);
		return mapper.toResponse(drug);
	}

	@Transactional
	public DispensedDrugs dispense(Integer drugId, Integer quantity, String dispensedByUsername) {
		if (quantity == null || quantity <= 0) {
			throw new IllegalArgumentException("Dispensed quantity must be positive");
		}
		if (dispensedByUsername == null || dispensedByUsername.isBlank()) {
			throw new IllegalArgumentException("Dispensing user is required");
		}

		Drug drug = drugRepository.findById(drugId)
				.orElseThrow(() -> new DrugNotFoundException(drugId));
		User dispensedBy = userRepository.findByUsername(dispensedByUsername)
				.orElseThrow(() -> new UserNotFoundException(dispensedByUsername));

		List<Batch> availableBatches = batchRepository.findAvailableByDrugIdForUpdate(drugId, YearMonth.now());
		long availableQuantity = availableBatches.stream()
				.mapToLong(Batch::getQuantityLeft)
				.sum();
		if (availableQuantity < quantity) {
			throw new IllegalStateException("Insufficient unexpired stock for drug " + drugId);
		}

		DispensedDrugs dispense = new DispensedDrugs();
		dispense.setDispensedDateTime(LocalDateTime.now());
		dispense.setDispensedBy(dispensedBy);

		int remainingQuantity = quantity;
		for (Batch batch : availableBatches) {
			if (remainingQuantity == 0) {
				break;
			}

			int dispensedQuantity = Math.min(remainingQuantity, batch.getQuantityLeft());
			batch.decreaseQuantityLeft(dispensedQuantity);

			DispensedDrug line = new DispensedDrug();
			line.setBatch(batch);
			line.setQuantity(dispensedQuantity);
			line.setUnitPrice(drug.getSellingPrice());
			dispense.addDispensedDrug(line);
			remainingQuantity -= dispensedQuantity;
		}

		return dispensedDrugsRepository.save(dispense);
	}
}