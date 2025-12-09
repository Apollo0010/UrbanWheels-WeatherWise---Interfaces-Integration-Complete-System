package pt.ul.fc.css.urbanwheels;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.model.maintenance.Maintenance;
import pt.ul.fc.css.urbanwheels.model.station.Station;
import pt.ul.fc.css.urbanwheels.model.user.Admin;
import pt.ul.fc.css.urbanwheels.repository.BicycleRepository;
import pt.ul.fc.css.urbanwheels.repository.StationRepository;
import pt.ul.fc.css.urbanwheels.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class MaintenanceControllerTest {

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

    @Test
    void testRegisterMaintenance_Success() throws Exception {
        // Criar admin (email, nome)
        Admin admin = new Admin("maria-admin@example.com", "maria-admin");
        Admin savedAdmin = userRepository.save(admin);

        // Criar estação
        Station station = new Station("Estação Centro", 10, "Lisboa");
        Station savedStation = stationRepository.save(station);

        // Criar bicicleta DISPONIVEL
        Bicycle bicycle = new Bicycle("BTT-XPTO", BikeStatus.DISPONIVEL, savedStation);
        Bicycle savedBicycle = bicycleRepository.save(bicycle);

        // Caso G: registar manutenção
        String response =
                mockMvc.perform(
                                post("/api/maintenances")
                                        .param("adminId", savedAdmin.getId().toString())
                                        .param("bicycleId", savedBicycle.getId().toString())
                                        .param("description", "Avaria nas rodas")
                                        .param("cost", "25.5"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").exists())
                        .andExpect(jsonPath("$.bicycle.id").value(savedBicycle.getId().intValue()))
                        .andExpect(jsonPath("$.admin.id").value(savedAdmin.getId().intValue()))
                        .andExpect(jsonPath("$.description").value("Avaria nas rodas"))
                        .andExpect(jsonPath("$.cost").value(25.5))
                        .andExpect(jsonPath("$.date").exists())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        // Confirmar pelo objeto também (opcional, mas útil para a defesa)
        Maintenance maintenance = objectMapper.readValue(response, Maintenance.class);

        Bicycle updatedBicycle = bicycleRepository.findById(savedBicycle.getId()).orElseThrow();

        // Bicicleta deve estar EM_MANUTENCAO depois da manutenção
        assert updatedBicycle.getStatus() == BikeStatus.EM_MANUTENCAO;
    }
}
