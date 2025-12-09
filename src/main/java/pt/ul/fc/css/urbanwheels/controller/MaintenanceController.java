package pt.ul.fc.css.urbanwheels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.urbanwheels.model.maintenance.Maintenance;
import pt.ul.fc.css.urbanwheels.service.MaintenanceService;

@RestController
@RequestMapping("/api/maintenances")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    // Caso de uso G: Registar uma nova operação de manutenção para uma bicicleta
    @PostMapping
    public ResponseEntity<Maintenance> registerMaintenance(
            @RequestParam Long adminId,
            @RequestParam Long bicycleId,
            @RequestParam String description,
            @RequestParam double cost) {

        Maintenance maintenance =
                maintenanceService.registerMaintenance(adminId, bicycleId, description, cost);

        return ResponseEntity.ok(maintenance);
    }
}
