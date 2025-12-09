package pt.ul.fc.css.urbanwheels.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.repository.BicycleRepository;

import java.util.List;

@Service
public class BicycleService {

    @Autowired
    private BicycleRepository bicycleRepository;

    public List<Bicycle> getAllBicycles(BikeStatus status) {
        if (status != null) {
            return bicycleRepository.findByStatus(status);
        }
        return bicycleRepository.findAll();
    }

    public Bicycle getBicycle(Long id) {
        return bicycleRepository.findById(id).orElse(null);
    }

    public Bicycle createBicycle(Bicycle bicycle) {
        if (bicycle.getId() != null) {
            throw new IllegalArgumentException("New bicycle cannot have a preset ID");
        }
        return bicycleRepository.save(bicycle);
    }

    public Bicycle updateBicycle(Long id, Bicycle bicycle) {
        Bicycle existing = bicycleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bicycle not found"));

        existing.setModel(bicycle.getModel());
        existing.setStatus(bicycle.getStatus());
        existing.setCurrentStation(bicycle.getCurrentStation());

        return bicycleRepository.save(existing);
    }

    
    public Bicycle updateBicycleStatus(Long id, BikeStatus newStatus) {
        Bicycle bicycle = bicycleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bicycle not found"));
        
        // IMPORTANTE: Validar regras de negócio
        if (bicycle.getStatus() == BikeStatus.EM_USO && newStatus == BikeStatus.DISPONIVEL) {
            // Não pode ficar disponível sem ter estação associada
            if (bicycle.getCurrentStation() == null) {
                throw new IllegalArgumentException("Cannot set bicycle as available without a station");
            }
        }
        
        bicycle.setStatus(newStatus);
        return bicycleRepository.save(bicycle);
    }

    public void deleteBicycle(Long id) {
        if (!bicycleRepository.existsById(id)) {
            throw new IllegalArgumentException("Bicycle not found");
        }
        bicycleRepository.deleteById(id);
    }
}