package ng.ourchemo.data.repositories;

import jakarta.persistence.LockModeType;
import ng.ourchemo.data.models.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Integer> {

	List<Batch> findByDrugId(Integer drugId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select batch from Batch batch where batch.id = :id")
	Optional<Batch> findByIdForUpdate(@Param("id") Integer id);

}
