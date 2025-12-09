package pt.ul.fc.css.urbanwheels.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.ul.fc.css.urbanwheels.model.station.Station;
import pt.ul.fc.css.urbanwheels.repository.StationRepository;

import java.util.List;

@Service
public class StationService {

    @Autowired
    private StationRepository stationRepository;

    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    public Station getStation(Long id) {
        return stationRepository.findById(id).orElse(null);
    }

    public Station createStation(Station station) {
        if (station.getId() != null) {
            throw new IllegalArgumentException("New station cannot have a preset ID");
        }
        return stationRepository.save(station);
    }

    public Station updateStation(Long id, Station station) {
        Station existing = stationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Station not found"));

        existing.setName(station.getName());
        existing.setCapacity(station.getCapacity());
        existing.setLocation(station.getLocation());

        return stationRepository.save(existing);
    }

    public void deleteStation(Long id) {
        if (!stationRepository.existsById(id)) {
            throw new IllegalArgumentException("Station not found");
        }
        stationRepository.deleteById(id);
    }
}
