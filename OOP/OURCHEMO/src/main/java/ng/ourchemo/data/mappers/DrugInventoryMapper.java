package ng.ourchemo.data.mappers;

import ng.ourchemo.data.dto.AddStockRequest;
import ng.ourchemo.data.dto.BatchInventoryResponse;
import ng.ourchemo.data.dto.DrugInventoryResponse;
import ng.ourchemo.data.models.Batch;
import ng.ourchemo.data.models.Drug;
import org.springframework.stereotype.Component;

@Component
public class DrugInventoryMapper {

	public Batch toBatch(AddStockRequest request) {
		Batch batch = new Batch();
		batch.setQuantityLeft(request.quantity());
		batch.setPurchaseQuantity(request.quantity());
		batch.setCostPrice(request.costPrice());
		batch.setPurchaseDate(request.purchaseDate());
		batch.setExpiryYearMonth(request.expiryYearMonth());
		return batch;
	}

	public DrugInventoryResponse toResponse(Drug drug) {
		return new DrugInventoryResponse(
				drug.getId(),
				drug.getName(),
				drug.getBrand(),
				drug.getSellingPrice(),
				drug.getQuantity(),
				drug.getBatches().stream()
						.map(this::toResponse)
						.toList());
	}

	private BatchInventoryResponse toResponse(Batch batch) {
		return new BatchInventoryResponse(
				batch.getId(),
				batch.getQuantityLeft(),
				batch.getPurchaseQuantity(),
				batch.getCostPrice(),
				batch.getPurchaseDate(),
				batch.getExpiryYearMonth());
	}
}