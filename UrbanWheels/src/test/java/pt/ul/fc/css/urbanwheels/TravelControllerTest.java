package pt.ul.fc.css.urbanwheels;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.model.enums.SubscriptionType;
import pt.ul.fc.css.urbanwheels.model.station.Station;
import pt.ul.fc.css.urbanwheels.model.travel.Travel;
import pt.ul.fc.css.urbanwheels.model.user.Client;
import pt.ul.fc.css.urbanwheels.repository.BicycleRepository;
import pt.ul.fc.css.urbanwheels.repository.StationRepository;
import pt.ul.fc.css.urbanwheels.repository.TravelRepository;
import pt.ul.fc.css.urbanwheels.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class TravelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private BicycleRepository bicycleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TravelRepository travelRepository;

    @Test
    void testStartTravel_Success() throws Exception {
        // Criar estação de origem
        Station station = new Station("Estação Centro", 10, "Lisboa");
        Station savedStation = stationRepository.save(station);

        // Criar cliente (email, nome, subscrição)
        Client client = new Client("joao@example.com", "joao", SubscriptionType.ANUAL);
        Client savedClient = userRepository.save(client);

        // Criar bicicleta DISPONIVEL na estação de origem
        Bicycle bicycle = new Bicycle("BTT-XPTO", BikeStatus.DISPONIVEL, savedStation);
        Bicycle savedBicycle = bicycleRepository.save(bicycle);

        // Fazer checkout (Caso K)
        mockMvc.perform(post("/api/travels/checkout")
                        .param("clientId", savedClient.getId().toString())
                        .param("bicycleId", savedBicycle.getId().toString())
                        .param("stationOriginId", savedStation.getId().toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.bicycle.id").value(savedBicycle.getId().intValue()))
                .andExpect(jsonPath("$.bicycle.status").value("EM_USO"))
                .andExpect(jsonPath("$.stationOrigin.id").value(savedStation.getId().intValue()))
                .andExpect(jsonPath("$.startTime").exists())
                .andExpect(jsonPath("$.endTime").doesNotExist());
    }

    @Test
    void testEndTravel_Success() throws Exception {
        // Criar estação (origem e destino)
        Station station = new Station("Estação Central", 15, "Porto");
        Station savedStation = stationRepository.save(station);

        // Criar cliente
        Client client = new Client("ana@example.com", "ana", SubscriptionType.OCASIONAL);
        Client savedClient = userRepository.save(client);

        // Criar bicicleta DISPONIVEL na estação
        Bicycle bicycle = new Bicycle("CityBike", BikeStatus.DISPONIVEL, savedStation);
        Bicycle savedBicycle = bicycleRepository.save(bicycle);

        // Fazer checkout (Caso K)
        String checkoutResponse =
                mockMvc.perform(post("/api/travels/checkout")
                                .param("clientId", savedClient.getId().toString())
                                .param("bicycleId", savedBicycle.getId().toString())
                                .param("stationOriginId", savedStation.getId().toString())
                                .accept(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        Travel startedTravel = objectMapper.readValue(checkoutResponse, Travel.class);

        // Fazer checkin (Caso L)
        mockMvc.perform(post("/api/travels/checkin")
                        .param("clientId", savedClient.getId().toString())
                        .param("bicycleId", savedBicycle.getId().toString())
                        .param("stationDestinationId", savedStation.getId().toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(startedTravel.getId().intValue()))
                .andExpect(jsonPath("$.bicycle.id").value(savedBicycle.getId().intValue()))
                .andExpect(jsonPath("$.bicycle.status").value("DISPONIVEL"))
                .andExpect(jsonPath("$.stationDestination.id").value(savedStation.getId().intValue()))
                .andExpect(jsonPath("$.startTime").exists())
                .andExpect(jsonPath("$.endTime").exists());
    }
}
