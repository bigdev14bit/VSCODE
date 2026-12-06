package ng.ourchemo.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class DispensedDrug {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private int unitPrice;

	private int quantity;

	@ManyToOne(optional = false)
	@JoinColumn(name = "batch_id", nullable = false)
	private Batch batch;

	@ManyToOne(optional = false)
	@JoinColumn(name = "dispensed_drugs_id", nullable = false)
	private DispensedDrugs dispensedDrugs;

	public Integer getId() {
		return id;
	}

	public int getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(int unitPrice) {
		if (unitPrice < 0) {
			throw new IllegalArgumentException("Unit price cannot be negative");
		}
		this.unitPrice = unitPrice;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("Dispensed quantity must be positive");
		}
		this.quantity = quantity;
	}

	public Integer getBatchId() {
		return batch == null ? null : batch.getId();
	}

	public Batch getBatch() {
		return batch;
	}

	public void setBatch(Batch batch) {
		this.batch = batch;
	}

	public Drug getDrug() {
		return batch == null ? null : batch.getDrug();
	}

	public DispensedDrugs getDispensedDrugs() {
		return dispensedDrugs;
	}

	public void setDispensedDrugs(DispensedDrugs dispensedDrugs) {
		this.dispensedDrugs = dispensedDrugs;
	}

}
