package pt.ul.fc.css.urbanwheels.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.urbanwheels.model.travel.Travel;
import pt.ul.fc.css.urbanwheels.service.TravelService;

@RestController
@RequestMapping("/api/travels")
public class TravelController {

    private final TravelService travelService;

    public TravelController(TravelService travelService) {
        this.travelService = travelService;
    }

    // Caso de uso K: Levantar bicicleta
    @PostMapping("/checkout")
    public ResponseEntity<?> startTravel(
            @RequestParam Long clientId,
            @RequestParam Long bicycleId,
            @RequestParam Long stationOriginId) {

        try {
            Travel created = travelService.startTravel(clientId, bicycleId, stationOriginId);
            return ResponseEntity.ok(created);

        } catch (IllegalArgumentException e) {
            // Algo não existe ou utilizador não é cliente
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            // Regras de negócio não cumpridas
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    // Caso de uso L : Entregar bicicleta
    @PostMapping("/checkin")
    public ResponseEntity<?> endTravel(
            @RequestParam Long clientId,
            @RequestParam Long bicycleId,
            @RequestParam Long stationDestinationId) {

        try {
            Travel finished = travelService.endTravel(clientId, bicycleId, stationDestinationId);
            return ResponseEntity.ok(finished);

        // Algo não existe
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

}
