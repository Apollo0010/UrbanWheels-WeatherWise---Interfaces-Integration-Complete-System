
package pt.ul.fc.css.urbanwheels.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.model.maintenance.Maintenance;
import pt.ul.fc.css.urbanwheels.model.user.Admin;
import pt.ul.fc.css.urbanwheels.model.user.User;
import pt.ul.fc.css.urbanwheels.repository.BicycleRepository;
import pt.ul.fc.css.urbanwheels.repository.MaintenanceRepository;
import pt.ul.fc.css.urbanwheels.repository.UserRepository;

@Service
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final BicycleRepository bicycleRepository;
    private final UserRepository userRepository;

    public MaintenanceService(MaintenanceRepository maintenanceRepository,
                            BicycleRepository bicycleRepository,
                            UserRepository userRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.bicycleRepository = bicycleRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Maintenance registerMaintenance(Long adminId,
                                        Long bicycleId,
                                        String description,
                                        double cost) {

        // 1) Procurar a bicicleta ou então responder com erro
        Bicycle bicycle = bicycleRepository.findById(bicycleId).orElseThrow(() -> new IllegalArgumentException("Bicicleta não encontrada"));

        // 2) Procurar o utilizador e garantir que é Admin ou então responder com erro
        User user = userRepository.findById(adminId).orElseThrow(() -> new IllegalArgumentException("Utilizador não encontrado"));

        if (!(user instanceof Admin admin)) {throw new IllegalArgumentException("Utilizador não é um administrador");
        }

        // 3) Criar o registo de manutenção em memória
        Maintenance maintenance = new Maintenance();
        maintenance.setBicycle(bicycle);
        maintenance.setAdmin(admin);
        maintenance.setDate(LocalDateTime.now());
        maintenance.setDescription(description);
        maintenance.setCost(cost);

        // 4) Atualizar o estado da bicicleta para EM_MANUTENCAO
        bicycle.setStatus(BikeStatus.EM_MANUTENCAO);
        bicycleRepository.save(bicycle);

        // 5) Guardar e devolver a manutenção criada
        return maintenanceRepository.save(maintenance);
    }
}
