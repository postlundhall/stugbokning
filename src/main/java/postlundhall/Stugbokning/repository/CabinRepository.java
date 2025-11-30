package postlundhall.Stugbokning.repository;

import postlundhall.Stugbokning.model.Cabin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CabinRepository extends JpaRepository<Cabin, Long> {
}
