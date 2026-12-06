package ng.ourchemo.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.time.YearMonth;

@Entity
public class Batch {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private int quantityLeft;

	private int costPrice;

	private int purchaseQuantity;

	private LocalDate purchaseDate;

	private YearMonth expiryYearMonth;

	@ManyToOne
	@JoinColumn(name = "drug_id")
	private Drug drug;

	public Integer getId() {
		return id;
	}

	public int getQuantityLeft() {
		return quantityLeft;
	}

	public void setQuantityLeft(int quantityLeft) {
		if (quantityLeft < 0) {
			throw new IllegalArgumentException("Quantity left cannot be negative");
		}
		this.quantityLeft = quantityLeft;
	}

	public void decreaseQuantityLeft(int quantity) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("Dispensed quantity must be positive");
		}
		if (quantity > quantityLeft) {
			throw new IllegalStateException("Insufficient batch stock");
		}
		quantityLeft -= quantity;
	}

	public int getCostPrice() {
		return costPrice;
	}

	public void setCostPrice(int costPrice) {
		this.costPrice = costPrice;
	}

	public int getPurchaseQuantity() {
		return purchaseQuantity;
	}

	public void setPurchaseQuantity(int purchaseQuantity) {
		if (purchaseQuantity < 0) {
			throw new IllegalArgumentException("Purchase quantity cannot be negative");
		}
		this.purchaseQuantity = purchaseQuantity;
	}

	public LocalDate getPurchaseDate() {
		return purchaseDate;
	}

	public void setPurchaseDate(LocalDate purchaseDate) {
		this.purchaseDate = purchaseDate;
	}

	public YearMonth getExpiryYearMonth() {
		return expiryYearMonth;
	}

	public void setExpiryYearMonth(YearMonth expiryYearMonth) {
		this.expiryYearMonth = expiryYearMonth;
	}

	public Drug getDrug() {
		return drug;
	}

	public void setDrug(Drug drug) {
		this.drug = drug;
	}

}
