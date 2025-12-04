package postlundhall.stugbokning2.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import postlundhall.stugbokning2.Model.Cabin;

public interface CabinRepository extends JpaRepository<Cabin, Long> {}