package ng.ourchemo.data.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Drug {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String brand;

	private int sellingPrice;

	@OneToMany(mappedBy = "drug", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Batch> batches = new ArrayList<>();

	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public int getSellingPrice() {
		return sellingPrice;
	}

	public void setSellingPrice(int sellingPrice) {
		this.sellingPrice = sellingPrice;
	}

	public int getQuantity() {
		return batches.stream().mapToInt(Batch::getQuantityLeft).reduce(0, Math::addExact);
	}

	public List<Batch> getBatches() {
		return batches;
	}

	public void addBatch(Batch batch) {
		batches.add(batch);
		batch.setDrug(this);
	}

}
