package ng.ourchemo.data.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DispensedDrugs {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private LocalDateTime dispensedDateTime;

	@ManyToOne
	@JoinColumn(name = "dispensed_by_id")
	private User dispensedBy;

	@OneToMany(mappedBy = "dispensedDrugs", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<DispensedDrug> dispensedDrug = new ArrayList<>();

	public Integer getId() {
		return id;
	}

	public LocalDateTime getDispensedDateTime() {
		return dispensedDateTime;
	}

	public void setDispensedDateTime(LocalDateTime dispensedDateTime) {
		this.dispensedDateTime = dispensedDateTime;
	}

	public User getDispensedBy() {
		return dispensedBy;
	}

	public void setDispensedBy(User dispensedBy) {
		this.dispensedBy = dispensedBy;
	}

	public List<DispensedDrug> getDispensedDrug() {
		return dispensedDrug;
	}

	public void addDispensedDrug(DispensedDrug line) {
		dispensedDrug.add(line);
		line.setDispensedDrugs(this);
	}

}
