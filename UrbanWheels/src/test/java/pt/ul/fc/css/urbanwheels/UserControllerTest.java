package pt.ul.fc.css.urbanwheels;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

import pt.ul.fc.css.urbanwheels.model.bike.Bicycle;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.model.enums.SubscriptionType;
import pt.ul.fc.css.urbanwheels.model.station.Station;
import pt.ul.fc.css.urbanwheels.model.travel.Travel;
import pt.ul.fc.css.urbanwheels.model.user.Admin;
import pt.ul.fc.css.urbanwheels.model.user.Client;
import pt.ul.fc.css.urbanwheels.repository.BicycleRepository;
import pt.ul.fc.css.urbanwheels.repository.StationRepository;
import pt.ul.fc.css.urbanwheels.repository.TravelRepository;
import pt.ul.fc.css.urbanwheels.repository.UserRepository;


@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TravelRepository travelRepository;

    @Autowired
    private BicycleRepository bicycleRepository;

    @Autowired
    private StationRepository stationRepository;

    
    // ===== CASO DE USO H: Registar novo utilizador =====
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.BEFORE_METHOD)    
    @Test
    void testCreateClient_Success() throws Exception {
        Client client = new Client("joao@example.com", "João Silva", SubscriptionType.ANUAL);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("joao@example.com"))
                .andExpect(jsonPath("$.name").value("João Silva"))
                .andExpect(jsonPath("$.subscriptionType").value("ANUAL"))
                .andExpect(jsonPath("$.type").value("client"));
    }

    @DirtiesContext
    @Test
    void testCreateAdmin_Success() throws Exception {
        Admin admin = new Admin("admin@example.com", "Admin Urban");

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("admin@example.com"))
                .andExpect(jsonPath("$.name").value("Admin Urban"))
                .andExpect(jsonPath("$.subscriptionType").doesNotExist()) // Admin não tem subscription
                .andExpect(jsonPath("$.type").value("admin"));
    }

    @Test
    void testCreateUser_WithPresetId_ShouldFail() throws Exception {
        Client client = new Client("preset@example.com", "Preset User", SubscriptionType.OCASIONAL);
        client.setId(999L);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateUser_DuplicateEmail_ShouldFail() throws Exception {
        // Criar primeiro utilizador
        Client client1 = new Client("duplicate@example.com", "User 1", SubscriptionType.ANUAL);
        userRepository.save(client1);

        // Tentar criar segundo com mesmo email
        Client client2 = new Client("duplicate@example.com", "User 2", SubscriptionType.OCASIONAL);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(client2)))
                .andExpect(status().isBadRequest());
    }

    // ===== CASO DE USO I: Listar todos os utilizadores =====
    @Test
    void testGetAllUsers_Success() throws Exception {
        // Criar múltiplos utilizadores
        userRepository.save(new Client("user1@example.com", "User 1", SubscriptionType.ANUAL));
        userRepository.save(new Admin("admin1@example.com", "Admin 1"));
        userRepository.save(new Client("user2@example.com", "User 2", SubscriptionType.OCASIONAL));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void testGetAllUsers_Empty() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ===== CASO DE USO J: Obter detalhes de utilizador =====

    @Test
    void testGetUserById_Success() throws Exception {
        Client client = userRepository.save(
            new Client("getuser@example.com", "Get User", SubscriptionType.ANUAL)
        );

        mockMvc.perform(get("/api/users/" + client.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(client.getId()))
                .andExpect(jsonPath("$.email").value("getuser@example.com"))
                .andExpect(jsonPath("$.name").value("Get User"));
    }

    @Test
    void testGetUserById_NotFound() throws Exception {
        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound());
    }

    // ===== CASO DE USO J: Histórico de viagens =====

        @Test
    void testGetUserTravels_Success() throws Exception {
        // Criar client
        Client client = userRepository.save(
            new Client("traveler@example.com", "Traveler User", SubscriptionType.ANUAL)
        );

        // Criar estações e bicicleta
        Station station1 = stationRepository.save(new Station("Estação A", 20, "Lisboa"));
        Station station2 = stationRepository.save(new Station("Estação B", 15, "Porto"));
        Bicycle bicycle = bicycleRepository.save(
            new Bicycle("Model X", BikeStatus.EM_USO, null)
        );

        // Criar viagens para o client (usando setters, já não há construtor completo)
        Travel travel1 = new Travel();
        travel1.setClient(client);
        travel1.setBicycle(bicycle);
        travel1.setStationOrigin(station1);
        travel1.setStationDestination(station2);
        travel1.setStartTime(LocalDateTime.now().minusDays(2));
        travel1.setEndTime(LocalDateTime.now().minusDays(2).plusHours(1));

        Travel travel2 = new Travel();
        travel2.setClient(client);
        travel2.setBicycle(bicycle);
        travel2.setStationOrigin(station2);
        travel2.setStationDestination(station1);
        travel2.setStartTime(LocalDateTime.now().minusDays(1));
        travel2.setEndTime(LocalDateTime.now().minusDays(1).plusHours(2));

        travelRepository.save(travel1);
        travelRepository.save(travel2);

        // Obter histórico de viagens
        mockMvc.perform(get("/api/users/" + client.getId() + "/travels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].stationOrigin.name").value("Estação A"))
                .andExpect(jsonPath("$[1].stationOrigin.name").value("Estação B"));
    }

    @Test
    void testGetUserTravels_ClientWithNoTravels() throws Exception {
        Client client = userRepository.save(
            new Client("notravels@example.com", "No Travels", SubscriptionType.OCASIONAL)
        );

        mockMvc.perform(get("/api/users/" + client.getId() + "/travels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testGetUserTravels_AdminShouldFail() throws Exception {
        // Criar admin
        Admin admin = userRepository.save(
            new Admin("admin@example.com", "Admin User")
        );

        // Tentar obter viagens de um admin (deve falhar)
        mockMvc.perform(get("/api/users/" + admin.getId() + "/travels"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetUserTravels_UserNotFound() throws Exception {
        mockMvc.perform(get("/api/users/999/travels"))
                .andExpect(status().isBadRequest());
    }

    // ===== Testes de UPDATE =====

    @Test
    void testUpdateClient_Success() throws Exception {
        // Criar client
        Client client = userRepository.save(
            new Client("update@example.com", "Original Name", SubscriptionType.OCASIONAL)
        );

        // Atualizar client
        Client updatedClient = new Client("newemail@example.com", "Updated Name", SubscriptionType.ANUAL);

        mockMvc.perform(put("/api/users/" + client.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedClient)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("newemail@example.com"))
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.subscriptionType").value("ANUAL"));
    }

    @Test
    void testUpdateUser_CannotChangeType() throws Exception {
        // Criar client
        Client client = userRepository.save(
            new Client("client@example.com", "Client User", SubscriptionType.ANUAL)
        );

        // Tentar atualizar para Admin (deve falhar)
        Admin admin = new Admin("admin@example.com", "Admin User");

        mockMvc.perform(put("/api/users/" + client.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(admin)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateUser_NotFound() throws Exception {
        Client client = new Client("notfound@example.com", "Not Found", SubscriptionType.ANUAL);

        mockMvc.perform(put("/api/users/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isBadRequest());
    }

    // ===== Teste de DELETE =====

    @Test
    void testDeleteUser_Success() throws Exception {
        Client client = userRepository.save(
            new Client("delete@example.com", "Delete User", SubscriptionType.OCASIONAL)
        );

        mockMvc.perform(delete("/api/users/" + client.getId()))
                .andExpect(status().isOk());

        // Verificar que foi deletado
        mockMvc.perform(get("/api/users/" + client.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteUser_NotFound_ShouldFail() throws Exception {
        mockMvc.perform(delete("/api/users/999"))
                .andExpect(status().isBadRequest());
    }

    // ===== Testes com diferentes tipos de subscrição =====

    @Test
    void testCreateUserWithDifferentSubscriptionTypes() throws Exception {
        // OCASIONAL
        Client clientOcasional = new Client("ocasional@example.com", "User Ocasional", SubscriptionType.OCASIONAL);
        
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clientOcasional)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subscriptionType").value("OCASIONAL"));

        // ANUAL
        Client clientAnual = new Client("anual@example.com", "User Anual", SubscriptionType.ANUAL);
        
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clientAnual)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subscriptionType").value("ANUAL"));
    }
}