package pt.ul.fc.css.urbanwheels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.service.BicycleService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bicycles")
public class BicycleController {

    private final BicycleService bicycleService;

    public BicycleController(BicycleService bicycleService) {
        this.bicycleService = bicycleService;
    }

    @GetMapping
    public List<Bicycle> getAll(@RequestParam(required = false) BikeStatus status) {
        return bicycleService.getAllBicycles(status);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bicycle> getById(@PathVariable Long id) {
        Bicycle bicycle = bicycleService.getBicycle(id);
        return bicycle != null ? ResponseEntity.ok(bicycle) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Bicycle bicycle) {
        try {
            Bicycle created = bicycleService.createBicycle(bicycle);
            return ResponseEntity.ok(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Bicycle bicycle) {
        try {
            Bicycle updatedBicycle = bicycleService.updateBicycle(id, bicycle);
            return ResponseEntity.ok(updatedBicycle);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            BikeStatus newStatus = BikeStatus.valueOf(body.get("status"));
            Bicycle updated = bicycleService.updateBicycleStatus(id, newStatus);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            bicycleService.deleteBicycle(id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}