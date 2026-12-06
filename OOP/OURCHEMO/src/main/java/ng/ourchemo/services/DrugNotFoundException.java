package ng.ourchemo.services;

public class DrugNotFoundException extends RuntimeException {

	public DrugNotFoundException(Integer drugId) {
		super("Drug not found: " + drugId);
	}
}