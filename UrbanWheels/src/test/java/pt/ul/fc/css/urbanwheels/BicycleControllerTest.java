package pt.ul.fc.css.urbanwheels;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.model.station.Station;
import pt.ul.fc.css.urbanwheels.repository.BicycleRepository;
import pt.ul.fc.css.urbanwheels.repository.StationRepository;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BicycleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private BicycleRepository bicycleRepository;

    @BeforeEach
    void setUp() {
        // Limpa a base de dados antes de cada teste
        bicycleRepository.deleteAll();
        stationRepository.deleteAll();
    }

    // ===== CASO DE USO D: Adicionar nova bicicleta =====
    
    @Test
    void testCreateBicycle_Success() throws Exception {
        Station station = new Station("Estação Central", 20, "Lisboa");
        Station savedStation = stationRepository.save(station);

        Bicycle bicycle = new Bicycle("Model X", BikeStatus.DISPONIVEL, savedStation);

        mockMvc.perform(post("/api/bicycles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bicycle)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.model").value("Model X"))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));
    }

    @Test
    void testCreateBicycle_WithPresetId_ShouldFail() throws Exception {
        Station station = new Station("Estação Norte", 15, "Porto");
        Station savedStation = stationRepository.save(station);

        Bicycle bicycle = new Bicycle("Model Y", BikeStatus.DISPONIVEL, savedStation);
        bicycle.setId(999L); // Tentar definir ID manualmente

        mockMvc.perform(post("/api/bicycles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bicycle)))
                .andExpect(status().isBadRequest());
    }

    // ===== CASO DE USO E: Listar todas as bicicletas (com filtro) =====
    
    @Test
    void testGetAllBicycles_WithoutFilter() throws Exception {
        // Criar múltiplas bicicletas com estados diferentes
        Station station = stationRepository.save(new Station("Estação Test", 20, "Lisboa"));
        
        bicycleRepository.save(new Bicycle("Model A", BikeStatus.DISPONIVEL, station));
        bicycleRepository.save(new Bicycle("Model B", BikeStatus.EM_MANUTENCAO, null));
        bicycleRepository.save(new Bicycle("Model C", BikeStatus.DISPONIVEL, station));

        mockMvc.perform(get("/api/bicycles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void testGetAllBicycles_FilterByDISPONIVEL() throws Exception {
        // Criar bicicletas com estados diferentes
        Station station = stationRepository.save(new Station("Estação Filter", 20, "Porto"));
        
        bicycleRepository.save(new Bicycle("Model 1", BikeStatus.DISPONIVEL, station));
        bicycleRepository.save(new Bicycle("Model 2", BikeStatus.EM_MANUTENCAO, null));
        bicycleRepository.save(new Bicycle("Model 3", BikeStatus.DISPONIVEL, station));
        bicycleRepository.save(new Bicycle("Model 4", BikeStatus.EM_USO, null));

        mockMvc.perform(get("/api/bicycles")
                .param("status", "DISPONIVEL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status").value("DISPONIVEL"))
                .andExpect(jsonPath("$[1].status").value("DISPONIVEL"));
    }

    @Test
    void testGetAllBicycles_FilterByEM_MANUTENCAO() throws Exception {
        Station station = stationRepository.save(new Station("Estação X", 15, "Faro"));
        
        bicycleRepository.save(new Bicycle("Model A", BikeStatus.DISPONIVEL, station));
        bicycleRepository.save(new Bicycle("Model B", BikeStatus.EM_MANUTENCAO, null));
        bicycleRepository.save(new Bicycle("Model C", BikeStatus.EM_MANUTENCAO, null));

        mockMvc.perform(get("/api/bicycles")
                .param("status", "EM_MANUTENCAO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].status", everyItem(is("EM_MANUTENCAO"))));
    }

    @Test
    void testGetBicycleById_Success() throws Exception {
        Station station = stationRepository.save(new Station("Estação Y", 10, "Coimbra"));
        Bicycle bicycle = bicycleRepository.save(new Bicycle("Model Z", BikeStatus.DISPONIVEL, station));

        mockMvc.perform(get("/api/bicycles/" + bicycle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bicycle.getId()))
                .andExpect(jsonPath("$.model").value("Model Z"));
    }

    @Test
    void testGetBicycleById_NotFound() throws Exception {
        mockMvc.perform(get("/api/bicycles/999"))
                .andExpect(status().isNotFound());
    }

    // ===== CASO DE USO F: Alterar o estado de uma bicicleta =====
    
    @Test
    void testUpdateBicycleStatus_Success() throws Exception {
        Station station = stationRepository.save(new Station("Estação Status", 20, "Lisboa"));
        Bicycle bicycle = bicycleRepository.save(new Bicycle("Model Status", BikeStatus.DISPONIVEL, station));

        // Preparar o body JSON para mudar o status
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "EM_MANUTENCAO");

        mockMvc.perform(patch("/api/bicycles/" + bicycle.getId() + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_MANUTENCAO"));
    }

    @Test
    void testUpdateBicycleStatus_ToEM_USO_Success() throws Exception {
        Station station = stationRepository.save(new Station("Estação Origem", 15, "Porto"));
        Bicycle bicycle = bicycleRepository.save(new Bicycle("Model Rent", BikeStatus.DISPONIVEL, station));

        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "EM_USO");

        mockMvc.perform(patch("/api/bicycles/" + bicycle.getId() + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_USO"));
    }

    @Test
    void testUpdateBicycleStatus_ToDISPONIVEL_WithoutStation_ShouldFail() throws Exception {
        // Criar bicicleta EM_USO sem estação
        Bicycle bicycle = bicycleRepository.save(new Bicycle("Model NoStation", BikeStatus.EM_USO, null));

        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "DISPONIVEL");

        mockMvc.perform(patch("/api/bicycles/" + bicycle.getId() + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateBicycleStatus_NonExistentBicycle_ShouldFail() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "EM_MANUTENCAO");

        mockMvc.perform(patch("/api/bicycles/999/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isNotFound());
    }

    // ===== Testes de UPDATE completo (PUT) =====
    
    @Test
    void testUpdateBicycle_Success() throws Exception {
        Station station = stationRepository.save(new Station("Estação Norte", 15, "Porto"));
        Bicycle bicycle = bicycleRepository.save(new Bicycle("Model A", BikeStatus.DISPONIVEL, station));

        Station newStation = stationRepository.save(new Station("Estação Sul", 10, "Faro"));
        Bicycle updatedBicycle = new Bicycle("Model B", BikeStatus.EM_MANUTENCAO, newStation);

        mockMvc.perform(put("/api/bicycles/" + bicycle.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedBicycle)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Model B"))
                .andExpect(jsonPath("$.status").value("EM_MANUTENCAO"));
    }

    @Test
    void testUpdateBicycle_NotFound() throws Exception {
        Station station = stationRepository.save(new Station("Estação X", 10, "Lisboa"));
        Bicycle bicycle = new Bicycle("Model X", BikeStatus.DISPONIVEL, station);

        mockMvc.perform(put("/api/bicycles/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bicycle)))
                .andExpect(status().isNotFound());
    }

    // ===== Teste de DELETE =====
    
    @Test
    void testDeleteBicycle_Success() throws Exception {
        Station station = stationRepository.save(new Station("Estação Delete", 10, "Faro"));
        Bicycle bicycle = bicycleRepository.save(new Bicycle("Model Delete", BikeStatus.DISPONIVEL, station));

        mockMvc.perform(delete("/api/bicycles/" + bicycle.getId()))
                .andExpect(status().isOk());

        // Verifica que foi deletada
        mockMvc.perform(get("/api/bicycles/" + bicycle.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteBicycle_NotFound_ShouldFail() throws Exception {
        mockMvc.perform(delete("/api/bicycles/999"))
                .andExpect(status().isBadRequest()); // Ou isNotFound() dependendo da tua implementação
    }
}