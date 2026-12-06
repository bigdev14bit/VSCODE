package ng.ourchemo.services;

import ng.ourchemo.data.dto.AddStockRequest;
import ng.ourchemo.data.dto.CreateDrugRequest;
import ng.ourchemo.data.mappers.DrugInventoryMapper;
import ng.ourchemo.data.models.Batch;
import ng.ourchemo.data.models.DispensedDrugs;
import ng.ourchemo.data.models.Drug;
import ng.ourchemo.data.models.User;
import ng.ourchemo.data.repositories.BatchRepository;
import ng.ourchemo.data.repositories.DispensedDrugsRepository;
import ng.ourchemo.data.repositories.DrugRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DrugInventoryServiceTest {

	private final DrugRepository drugRepository = mock(DrugRepository.class);
	private final BatchRepository batchRepository = mock(BatchRepository.class);
	private final DispensedDrugsRepository dispensedDrugsRepository = mock(DispensedDrugsRepository.class);
	private final DrugInventoryService service = new DrugInventoryService(
			drugRepository, batchRepository, dispensedDrugsRepository, new DrugInventoryMapper());

	private Drug drug;
	private Batch batch;

	@BeforeEach
	void setUp() {
		drug = new Drug();
		drug.setSellingPrice(500);
		batch = new Batch();
		batch.setPurchaseQuantity(10);
		batch.setQuantityLeft(10);
		drug.addBatch(batch);
		when(drugRepository.findById(1)).thenReturn(Optional.of(drug));
		when(batchRepository.findByIdForUpdate(2)).thenReturn(Optional.of(batch));
		when(dispensedDrugsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	void dispenseDecrementsTheSelectedBatchAndAssociatesTheSaleLine() {
		DispensedDrugs sale = service.dispense(1, 2, 3, new User());

		assertThat(batch.getQuantityLeft()).isEqualTo(7);
		assertThat(drug.getQuantity()).isEqualTo(7);
		assertThat(sale.getDispensedDrug()).singleElement().satisfies(line -> {
			assertThat(line.getBatch()).isSameAs(batch);
			assertThat(line.getDrug()).isSameAs(drug);
			assertThat(line.getQuantity()).isEqualTo(3);
			assertThat(line.getUnitPrice()).isEqualTo(500);
		});
	}

	@Test
	void dispenseRejectsBatchForAnotherDrugWithoutChangingStock() {
		Drug otherDrug = new Drug();
		Batch otherBatch = new Batch();
		otherBatch.setQuantityLeft(10);
		otherDrug.addBatch(otherBatch);
		when(batchRepository.findByIdForUpdate(2)).thenReturn(Optional.of(otherBatch));

		assertThatIllegalArgumentException()
				.isThrownBy(() -> service.dispense(1, 2, 1, new User()));

		assertThat(otherBatch.getQuantityLeft()).isEqualTo(10);
		verify(dispensedDrugsRepository, never()).save(any());
	}

	@Test
	void dispenseRejectsInsufficientStockWithoutSavingSale() {
		assertThatIllegalStateException()
				.isThrownBy(() -> service.dispense(1, 2, 11, new User()));

		assertThat(batch.getQuantityLeft()).isEqualTo(10);
		verify(dispensedDrugsRepository, never()).save(any());
	}

	@Test
	void addStockAddsAnInitiallyFullBatchAndReturnsTheAggregateQuantity() {
		when(drugRepository.save(drug)).thenReturn(drug);

		var response = service.addStock(
				1, new AddStockRequest(4, 250, LocalDate.of(2026, 12, 1), YearMonth.of(2028, 6)));

		assertThat(response.quantity()).isEqualTo(14);
		assertThat(response.batches()).hasSize(2);
		assertThat(response.batches().get(1).quantityLeft()).isEqualTo(4);
	}

	@Test
	void createsDrugWithNormalizedCatalogFieldsAndNoInitialStock() {
		when(drugRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		var response = service.createDrug(new CreateDrugRequest("  Paclitaxel ", "  Pfizer  ", 1200));

		assertThat(response.name()).isEqualTo("Paclitaxel");
		assertThat(response.brand()).isEqualTo("Pfizer");
		assertThat(response.sellingPrice()).isEqualTo(1200);
		assertThat(response.quantity()).isZero();
		assertThat(response.batches()).isEmpty();
	}

	@Test
	void rejectsInvalidOrDuplicateCatalogEntries() {
		assertThatIllegalArgumentException()
				.isThrownBy(() -> service.createDrug(new CreateDrugRequest(" ", "Pfizer", 1200)));
		assertThatIllegalArgumentException()
				.isThrownBy(() -> service.createDrug(new CreateDrugRequest("Paclitaxel", "Pfizer", -1)));

		when(drugRepository.findByNameAndBrand("Paclitaxel", "Pfizer")).thenReturn(Optional.of(drug));
		assertThatIllegalArgumentException()
				.isThrownBy(() -> service.createDrug(new CreateDrugRequest("Paclitaxel", "Pfizer", 1200)))
				.withMessageContaining("already exists");
		verify(drugRepository, never()).save(any());
	}

	@Test
	void returnsCatalogAndIndividualInventoryFromPersistedDrugs() {
		when(drugRepository.findAll()).thenReturn(List.of(drug));

		assertThat(service.getDrugCatalog()).singleElement()
				.satisfies(response -> assertThat(response.quantity()).isEqualTo(10));
		assertThat(service.getDrugInventory(1).quantity()).isEqualTo(10);
	}

	@Test
	void reportsMissingDrugForInventoryLookup() {
		when(drugRepository.findById(9)).thenReturn(Optional.empty());

		org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.getDrugInventory(9))
				.isInstanceOf(DrugNotFoundException.class);
	}
}