package pt.ul.fc.css.urbanwheels.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;

public interface BicycleRepository extends JpaRepository<Bicycle, Long> {
    List<Bicycle> findByStatus(BikeStatus status);
}