package ng.ourchemo.data.models;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DrugInventoryModelTest {

	@Test
	void drugQuantityIsTheSumOfItsBatchStock() {
		Drug drug = new Drug();

		Batch firstBatch = new Batch();
		firstBatch.setQuantityLeft(8);
		drug.addBatch(firstBatch);

		Batch secondBatch = new Batch();
		secondBatch.setQuantityLeft(7);
		drug.addBatch(secondBatch);

		assertThat(drug.getQuantity()).isEqualTo(15);
	}

	@Test
	void decreasingBatchStockRejectsInvalidOrUnavailableQuantities() {
		Batch batch = new Batch();
		batch.setQuantityLeft(5);

		batch.decreaseQuantityLeft(3);

		assertThat(batch.getQuantityLeft()).isEqualTo(2);
		org.assertj.core.api.Assertions.assertThatIllegalArgumentException()
				.isThrownBy(() -> batch.decreaseQuantityLeft(0));
		org.assertj.core.api.Assertions.assertThatIllegalStateException()
				.isThrownBy(() -> batch.decreaseQuantityLeft(3));
		assertThat(batch.getQuantityLeft()).isEqualTo(2);
	}
}