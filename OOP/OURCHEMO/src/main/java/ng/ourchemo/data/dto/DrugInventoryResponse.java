package ng.ourchemo.data.dto;

import java.util.List;

public record DrugInventoryResponse(
		Integer drugId,
		String name,
		String brand,
		int sellingPrice,
		int quantity,
		List<BatchInventoryResponse> batches) {
}