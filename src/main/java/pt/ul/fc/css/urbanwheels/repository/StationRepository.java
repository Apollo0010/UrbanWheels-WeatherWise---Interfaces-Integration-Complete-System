package pt.ul.fc.css.urbanwheels.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.ul.fc.css.urbanwheels.model.station.Station;

public interface StationRepository extends JpaRepository<Station, Long> {
}