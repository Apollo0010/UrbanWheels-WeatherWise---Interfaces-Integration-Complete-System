
package pt.ul.fc.css.urbanwheels.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.ul.fc.css.urbanwheels.model.maintenance.Maintenance;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
}