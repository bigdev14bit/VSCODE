package ng.ourchemo.data.mappers;

import ng.ourchemo.data.dto.DispenseResponse;
import ng.ourchemo.data.dto.DispensedDrugLineResponse;
import ng.ourchemo.data.models.DispensedDrugs;
import org.springframework.stereotype.Component;

@Component
public class DispenseMapper {

	public DispenseResponse toResponse(DispensedDrugs dispense) {
		return new DispenseResponse(
				dispense.getId(),
				dispense.getDispensedDateTime(),
				dispense.getDispensedBy().getId(),
				dispense.getDispensedDrug().stream()
						.map(line -> new DispensedDrugLineResponse(
								line.getBatchId(), line.getQuantity(), line.getUnitPrice()))
						.toList());
	}
}