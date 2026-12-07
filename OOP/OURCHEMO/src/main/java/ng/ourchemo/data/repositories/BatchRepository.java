package ng.ourchemo.data.repositories;

import jakarta.persistence.LockModeType;
import ng.ourchemo.data.models.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.YearMonth;
import java.util.List;

public interface BatchRepository extends JpaRepository<Batch, Integer> {

	List<Batch> findByDrugId(Integer drugId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
		select batch from Batch batch
		where batch.drug.id = :drugId
			and batch.quantityLeft > 0
			and batch.expiryYearMonth >= :currentMonth
		order by batch.expiryYearMonth, batch.purchaseDate, batch.id
		""")
	List<Batch> findAvailableByDrugIdForUpdate(
			@Param("drugId") Integer drugId,
			@Param("currentMonth") YearMonth currentMonth);

}
