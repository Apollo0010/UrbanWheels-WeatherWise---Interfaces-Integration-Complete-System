
package pt.ul.fc.css.urbanwheels.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.ul.fc.css.urbanwheels.model.travel.Travel;

import java.util.Optional;

public interface TravelRepository extends JpaRepository<Travel, Long> {

    Optional<Travel> findByBicycleIdAndEndTimeIsNull(Long bicycleId);
}
