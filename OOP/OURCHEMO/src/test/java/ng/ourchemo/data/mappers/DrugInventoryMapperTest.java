package ng.ourchemo.data.mappers;

import ng.ourchemo.data.dto.AddStockRequest;
import ng.ourchemo.data.dto.DrugInventoryResponse;
import ng.ourchemo.data.models.Batch;
import ng.ourchemo.data.models.Drug;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

class DrugInventoryMapperTest {

	private final DrugInventoryMapper mapper = new DrugInventoryMapper();

	@Test
	void mapsNewStockIntoAnInitiallyFullBatch() {
		AddStockRequest request = new AddStockRequest(
				12, 250, LocalDate.of(2026, 12, 1), YearMonth.of(2028, 6));

		Batch batch = mapper.toBatch(request);

		assertThat(batch.getPurchaseQuantity()).isEqualTo(12);
		assertThat(batch.getQuantityLeft()).isEqualTo(12);
		assertThat(batch.getCostPrice()).isEqualTo(250);
	}

	@Test
	void mapsDrugQuantityFromRemainingBatchStock() {
		Drug drug = new Drug();
		drug.setName("Paracetamol");
		drug.setBrand("Emzor");

		Batch batch = new Batch();
		batch.setPurchaseQuantity(12);
		batch.setQuantityLeft(5);
		drug.addBatch(batch);

		DrugInventoryResponse response = mapper.toResponse(drug);

		assertThat(response.quantity()).isEqualTo(5);
		assertThat(response.batches()).singleElement()
				.satisfies(mappedBatch -> assertThat(mappedBatch.quantityLeft()).isEqualTo(5));
	}
}