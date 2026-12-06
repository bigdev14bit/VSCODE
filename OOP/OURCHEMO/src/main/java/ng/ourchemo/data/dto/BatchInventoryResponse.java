package ng.ourchemo.data.dto;

import java.time.LocalDate;
import java.time.YearMonth;

public record BatchInventoryResponse(
		Integer batchId,
		int quantityLeft,
		int purchaseQuantity,
		int costPrice,
		LocalDate purchaseDate,
		YearMonth expiryYearMonth) {
}