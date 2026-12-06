package ng.ourchemo.data.repositories;

import ng.ourchemo.data.models.Drug;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DrugRepository extends JpaRepository<Drug, Integer> {

	Optional<Drug> findByNameAndBrand(String name, String brand);

}
