package ng.ourchemo.controllers;

import ng.ourchemo.data.dto.BatchInventoryResponse;
import ng.ourchemo.data.dto.DrugInventoryResponse;
import ng.ourchemo.data.mappers.DispenseMapper;
import ng.ourchemo.data.models.Batch;
import ng.ourchemo.data.models.DispensedDrug;
import ng.ourchemo.data.models.DispensedDrugs;
import ng.ourchemo.data.models.Drug;
import ng.ourchemo.data.models.User;
import ng.ourchemo.services.DrugInventoryService;
import ng.ourchemo.services.DrugNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DrugControllerTest {

	private final DrugInventoryService inventoryService = mock(DrugInventoryService.class);
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new DrugController(inventoryService, new DispenseMapper()))
				.setControllerAdvice(new ApiExceptionHandler())
				.build();
	}

	@Test
	void createsCatalogEntryAndReturnsItsLocation() throws Exception {
		when(inventoryService.createDrug(any())).thenReturn(drugResponse(List.of()));

		mockMvc.perform(post("/api/drugs")
					.contentType(APPLICATION_JSON)
					.content("""
						{"name":"Paclitaxel","brand":"Pfizer","sellingPrice":1200}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/drugs/7"))
				.andExpect(jsonPath("$.drugId").value(7))
				.andExpect(jsonPath("$.quantity").value(0));
	}

	@Test
	void listsDrugCatalog() throws Exception {
		when(inventoryService.getDrugCatalog()).thenReturn(List.of(drugResponse(List.of())));

		mockMvc.perform(get("/api/drugs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Paclitaxel"))
				.andExpect(jsonPath("$[0].quantity").value(0));
	}

	@Test
	void looksUpInventoryAndReceivesStock() throws Exception {
		DrugInventoryResponse response = drugResponse(List.of(
				new BatchInventoryResponse(12, 8, 8, 400, LocalDate.of(2026, 12, 1), YearMonth.of(2028, 6))));
		when(inventoryService.getDrugInventory(7)).thenReturn(response);
		when(inventoryService.addStock(eq(7), any())).thenReturn(response);

		mockMvc.perform(get("/api/drugs/7"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.batches[0].batchId").value(12));
		mockMvc.perform(post("/api/drugs/7/stock")
					.contentType(APPLICATION_JSON)
					.content("""
						{"quantity":8,"costPrice":400,"purchaseDate":"2026-12-01","expiryYearMonth":"2028-06"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.batches[0].quantityLeft").value(8));
	}

	@Test
	void returnsNotFoundForUnknownDrug() throws Exception {
		when(inventoryService.getDrugInventory(404)).thenThrow(new DrugNotFoundException(404));

		mockMvc.perform(get("/api/drugs/404"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Drug not found: 404"));
	}

	@Test
	void returnsBadRequestForInvalidInventoryInput() throws Exception {
		when(inventoryService.addStock(eq(7), any())).thenThrow(new IllegalArgumentException("Quantity must be positive"));

		mockMvc.perform(post("/api/drugs/7/stock")
					.contentType(APPLICATION_JSON)
					.content("""
						{"quantity":0,"costPrice":400,"purchaseDate":"2026-12-01","expiryYearMonth":"2028-06"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Quantity must be positive"));
	}

	@Test
	void dispensesQuantityWithoutRequiringAClientSelectedBatch() throws Exception {
		User user = new User();
		Drug drug = new Drug();
		drug.setSellingPrice(1200);
		Batch batch = new Batch();
		batch.setQuantityLeft(5);
		drug.addBatch(batch);
		DispensedDrugs dispense = new DispensedDrugs();
		dispense.setDispensedBy(user);
		DispensedDrug line = new DispensedDrug();
		line.setBatch(batch);
		line.setQuantity(3);
		line.setUnitPrice(1200);
		dispense.addDispensedDrug(line);
		when(inventoryService.dispense(7, 3, "pharmacy")).thenReturn(dispense);

		mockMvc.perform(post("/api/drugs/7/dispenses")
					.principal(() -> "pharmacy")
					.contentType(APPLICATION_JSON)
					.content("""
						{"quantity":3}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].quantity").value(3))
				.andExpect(jsonPath("$.items[0].unitPrice").value(1200));
	}

	@Test
	void returnsConflictWhenUnexpiredInventoryIsInsufficient() throws Exception {
		when(inventoryService.dispense(7, 11, "pharmacy"))
				.thenThrow(new IllegalStateException("Insufficient unexpired stock for drug 7"));

		mockMvc.perform(post("/api/drugs/7/dispenses")
					.principal(() -> "pharmacy")
					.contentType(APPLICATION_JSON)
					.content("""
						{"quantity":11}
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Insufficient unexpired stock for drug 7"));
	}

	private DrugInventoryResponse drugResponse(List<BatchInventoryResponse> batches) {
		return new DrugInventoryResponse(7, "Paclitaxel", "Pfizer", 1200, batches.isEmpty() ? 0 : 8, batches);
	}
}