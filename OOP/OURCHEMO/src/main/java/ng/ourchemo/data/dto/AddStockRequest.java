package ng.ourchemo.data.dto;

import java.time.LocalDate;
import java.time.YearMonth;

public record AddStockRequest(int quantity, int costPrice, LocalDate purchaseDate, YearMonth expiryYearMonth) {
}