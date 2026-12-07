package ng.ourchemo.data.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DispenseResponse(
		Integer dispenseId,
		LocalDateTime dispensedDateTime,
		Integer dispensedByUserId,
		List<DispensedDrugLineResponse> items) {
}