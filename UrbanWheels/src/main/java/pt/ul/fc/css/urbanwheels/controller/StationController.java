package pt.ul.fc.css.urbanwheels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.ul.fc.css.urbanwheels.model.station.Station;
import pt.ul.fc.css.urbanwheels.service.StationService;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping
    public List<Station> getAll() {
        return stationService.getAllStations();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Station> getById(@PathVariable Long id) {
        Station station = stationService.getStation(id);
        return station != null ? ResponseEntity.ok(station) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Station create(@RequestBody Station station) {
        return stationService.createStation(station);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        stationService.deleteStation(id);
    }
}