package ng.ourchemo.controllers;

import ng.ourchemo.data.dto.AddStockRequest;
import ng.ourchemo.data.dto.CreateDrugRequest;
import ng.ourchemo.data.dto.DrugInventoryResponse;
import ng.ourchemo.services.DrugInventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/drugs")
public class DrugController {

	private final DrugInventoryService inventoryService;

	public DrugController(DrugInventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping
	public List<DrugInventoryResponse> getDrugCatalog() {
		return inventoryService.getDrugCatalog();
	}

	@PostMapping
	public ResponseEntity<DrugInventoryResponse> createDrug(@RequestBody CreateDrugRequest request) {
		DrugInventoryResponse response = inventoryService.createDrug(request);
		return ResponseEntity.created(URI.create("/api/drugs/" + response.drugId())).body(response);
	}

	@GetMapping("/{drugId}")
	public DrugInventoryResponse getDrugInventory(@PathVariable Integer drugId) {
		return inventoryService.getDrugInventory(drugId);
	}

	@PostMapping("/{drugId}/stock")
	public DrugInventoryResponse addStock(
			@PathVariable Integer drugId,
			@RequestBody AddStockRequest request) {
		return inventoryService.addStock(drugId, request);
	}
}