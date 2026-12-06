package ng.ourchemo.data.repositories;

import ng.ourchemo.data.models.Batch;
import ng.ourchemo.data.models.Drug;
import ng.ourchemo.data.models.User;
import ng.ourchemo.services.DrugInventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class DispensedDrugRepositoryTest {

	@Autowired
	private UserRepository users;

	@Autowired
	private DrugRepository drugs;

	@Autowired
	private DrugInventoryService inventoryService;

	@Test
	void savesADispenseWithItsLineAndBatch() {
		User user = new User();
		user.setUsername("pharmacy");
		user.setPassword("secret");
		user.setFullName("Pharmacy Staff");
		users.save(user);

		Drug drug = new Drug();
		drug.setName("Paracetamol");
		drug.setBrand("Emzor");
		drug.setSellingPrice(500);

		Batch batch = new Batch();
		batch.setQuantityLeft(100);
		batch.setCostPrice(200);
		batch.setPurchaseQuantity(100);
		batch.setPurchaseDate(LocalDate.of(2026, 1, 10));
		batch.setExpiryYearMonth(YearMonth.of(2028, 1));
		drug.addBatch(batch);
		drugs.saveAndFlush(drug);

		var saved = inventoryService.dispense(drug.getId(), batch.getId(), 2, user);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getDispensedDrug()).singleElement().satisfies(savedLine -> {
			assertThat(savedLine.getBatchId()).isEqualTo(batch.getId());
			assertThat(savedLine.getBatch()).isEqualTo(batch);
			assertThat(savedLine.getDrug().getBrand()).isEqualTo("Emzor");
		});
		assertThat(drugs.findByNameAndBrand("Paracetamol", "Emzor").orElseThrow().getQuantity()).isEqualTo(98);
		assertThat(batch.getQuantityLeft()).isEqualTo(98);
	}

}
