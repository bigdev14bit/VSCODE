package ng.ourchemo.data.repositories;

import ng.ourchemo.data.models.Batch;
import ng.ourchemo.data.models.Drug;
import ng.ourchemo.data.models.User;
import ng.ourchemo.services.DrugInventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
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

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void savesADispenseWithItsLineAndBatch() {
		User user = new User();
		user.setUsername("pharmacy");
		user.setPasswordHash(passwordEncoder.encode("secret"));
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
		batch.setExpiryYearMonth(YearMonth.now().plusMonths(12));
		drug.addBatch(batch);
		drugs.saveAndFlush(drug);

		var saved = inventoryService.dispense(drug.getId(), 2, user.getUsername());

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getDispensedDrug()).singleElement().satisfies(savedLine -> {
			assertThat(savedLine.getBatchId()).isEqualTo(batch.getId());
			assertThat(savedLine.getBatch()).isEqualTo(batch);
			assertThat(savedLine.getDrug().getBrand()).isEqualTo("Emzor");
		});
		assertThat(drugs.findByNameAndBrand("Paracetamol", "Emzor").orElseThrow().getQuantity()).isEqualTo(98);
		assertThat(batch.getQuantityLeft()).isEqualTo(98);
	}

	@Test
	void automaticallyDispensesByExpiryAcrossEligibleBatchesAndSkipsExpiredStock() {
		User user = new User();
		user.setUsername("pharmacy-fefo");
		user.setPasswordHash(passwordEncoder.encode("secret"));
		users.save(user);

		Drug drug = new Drug();
		drug.setName("Docetaxel");
		drug.setBrand("Accord");
		drug.setSellingPrice(900);

		Batch earliestExpiry = batchWithStock(2, YearMonth.now().plusMonths(1));
		Batch laterExpiry = batchWithStock(5, YearMonth.now().plusMonths(2));
		Batch expired = batchWithStock(8, YearMonth.now().minusMonths(1));
		drug.addBatch(earliestExpiry);
		drug.addBatch(laterExpiry);
		drug.addBatch(expired);
		drugs.saveAndFlush(drug);

		var saved = inventoryService.dispense(drug.getId(), 4, user.getUsername());

		assertThat(saved.getDispensedDrug()).hasSize(2);
		assertThat(saved.getDispensedDrug()).extracting("batch").containsExactly(earliestExpiry, laterExpiry);
		assertThat(saved.getDispensedDrug()).extracting("quantity").containsExactly(2, 2);
		assertThat(earliestExpiry.getQuantityLeft()).isZero();
		assertThat(laterExpiry.getQuantityLeft()).isEqualTo(3);
		assertThat(expired.getQuantityLeft()).isEqualTo(8);
	}

	private Batch batchWithStock(int quantity, YearMonth expiryYearMonth) {
		Batch batch = new Batch();
		batch.setQuantityLeft(quantity);
		batch.setPurchaseQuantity(quantity);
		batch.setCostPrice(400);
		batch.setPurchaseDate(LocalDate.now());
		batch.setExpiryYearMonth(expiryYearMonth);
		return batch;
	}

}
