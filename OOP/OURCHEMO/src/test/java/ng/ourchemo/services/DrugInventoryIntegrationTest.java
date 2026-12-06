package ng.ourchemo.services;

import ng.ourchemo.data.dto.AddStockRequest;
import ng.ourchemo.data.dto.CreateDrugRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class DrugInventoryIntegrationTest {

	@Autowired
	private DrugInventoryService inventoryService;

	@Test
	void createsCatalogDrugReceivesStockAndReturnsAggregateInventory() {
		var created = inventoryService.createDrug(new CreateDrugRequest("Docetaxel", "Accord", 2500));
		assertThat(created.quantity()).isZero();

		var received = inventoryService.addStock(created.drugId(),
				new AddStockRequest(15, 700, LocalDate.of(2026, 12, 1), YearMonth.of(2028, 6)));
		var found = inventoryService.getDrugInventory(created.drugId());

		assertThat(received.quantity()).isEqualTo(15);
		assertThat(found.quantity()).isEqualTo(15);
		assertThat(found.batches()).singleElement()
				.satisfies(batch -> assertThat(batch.quantityLeft()).isEqualTo(15));
		assertThat(inventoryService.getDrugCatalog())
				.anySatisfy(drug -> assertThat(drug.drugId()).isEqualTo(created.drugId()));
	}
}