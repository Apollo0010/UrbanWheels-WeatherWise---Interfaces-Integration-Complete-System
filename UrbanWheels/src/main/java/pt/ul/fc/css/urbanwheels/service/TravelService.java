
package pt.ul.fc.css.urbanwheels.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.model.station.Station;
import pt.ul.fc.css.urbanwheels.model.travel.Travel;
import pt.ul.fc.css.urbanwheels.model.user.Client;
import pt.ul.fc.css.urbanwheels.model.user.User;
import pt.ul.fc.css.urbanwheels.repository.BicycleRepository;
import pt.ul.fc.css.urbanwheels.repository.StationRepository;
import pt.ul.fc.css.urbanwheels.repository.TravelRepository;
import pt.ul.fc.css.urbanwheels.repository.UserRepository;

@Service
public class TravelService {

    private final TravelRepository travelRepository;
    private final BicycleRepository bicycleRepository;
    private final StationRepository stationRepository;
    private final UserRepository userRepository;

    public TravelService(TravelRepository travelRepository,
                        BicycleRepository bicycleRepository,
                        StationRepository stationRepository,
                        UserRepository userRepository) {
        this.travelRepository = travelRepository;
        this.bicycleRepository = bicycleRepository;
        this.stationRepository = stationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Travel startTravel(Long clientId, Long bicycleId, Long stationOriginId) {

        // 1) Procurar a bicicleta ou então responder com erro
        Bicycle bicycle = bicycleRepository.findById(bicycleId).orElseThrow(() -> new IllegalArgumentException("Bicicleta não encontrada"));

        // 2) Validar se está DISPONIVEL ou então responder com erro
        if (bicycle.getStatus() != BikeStatus.DISPONIVEL) {throw new IllegalStateException("Bicicleta não está disponível");
        }

        // 3) Validar se a bicicleta se encontra na estação de origem indicada (através do ID) ou então responder com erro
        if (bicycle.getCurrentStation() == null || bicycle.getCurrentStation().getId() == null ||
            !bicycle.getCurrentStation().getId().equals(stationOriginId)) {throw new IllegalStateException("Bicicleta não está na estação de origem indicada");
        }

        // 4) Procurar a estação de origem ou então o responder com erro
        Station stationOrigin = stationRepository.findById(stationOriginId).orElseThrow(() -> new IllegalArgumentException("Estação de origem não encontrada"));

        // 5) Procurar o cliente ou então o responder com erro
        User user = userRepository.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Utilizador não encontrado"));

        if (!(user instanceof Client client)) {throw new IllegalArgumentException("Utilizador não é um cliente");
        }

        // 6) Criar a viagem (Travel) em memória e preencher os seus campos
        Travel travel = new Travel();
        travel.setBicycle(bicycle);
        travel.setClient(client);
        travel.setStationOrigin(stationOrigin);
        travel.setStartTime(LocalDateTime.now());

        // 7) Atualizar o estado da bicicleta
        bicycle.setStatus(BikeStatus.EM_USO);
        bicycle.setCurrentStation(null);

        // 8) Guardar a bicicleta atualizada
        bicycleRepository.save(bicycle);

        // 9) Guardar a viagem e devolver a viagem criada
        return travelRepository.save(travel);
    }

    @Transactional
    public Travel endTravel(Long clientId, Long bicycleId, Long stationDestinationId) {
        // 1) Procurar a bicicleta ou então responder com erro
        Bicycle bicycle = bicycleRepository.findById(bicycleId).orElseThrow(() -> new IllegalArgumentException("Bicicleta não encontrada"));

        // 2) Verificar se a bicicleta está EM_USO ou então responder com erro
        if (bicycle.getStatus() != BikeStatus.EM_USO) {throw new IllegalStateException("Bicicleta não está em uso");
        }

        // 3) Procurar o cliente ou então o responder com erro
        User user = userRepository.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Utilizador não encontrado"));

        if (!(user instanceof Client client)) {throw new IllegalArgumentException("Utilizador não é um cliente");
        }

        // 4) Procurar a estação de destino ou então o responder com erro
        Station stationDestination = stationRepository.findById(stationDestinationId).orElseThrow(() -> new IllegalArgumentException("Estação de destino não encontrada"));

        // 5) Encontrar a viagem ativa desta bicicleta ou então responder com erro
        Travel travel = travelRepository.findByBicycleIdAndEndTimeIsNull(bicycleId).orElseThrow(() -> new IllegalStateException("Não existe viagem ativa para esta bicicleta"));

        // Confirmar que esta viagem pertence a este cliente existente ou então responder com erro
        if (!travel.getClient().getId().equals(client.getId())) {throw new IllegalStateException("Esta viagem não pertence a este cliente");
        }

        // 6) Terminar a viagem em memória
        travel.setStationDestination(stationDestination);
        travel.setEndTime(LocalDateTime.now());

        // 7) Atualizar estado da bicicleta: volta a estar disponível na estação de destino
        bicycle.setStatus(BikeStatus.DISPONIVEL);
        bicycle.setCurrentStation(stationDestination);

        // 8) Guardar alterações
        bicycleRepository.save(bicycle);
        return travelRepository.save(travel);
    }
}
