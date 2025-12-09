package pt.ul.fc.css.urbanwheels;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pt.ul.fc.css.urbanwheels.model.station.Station;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class StationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateStation() throws Exception {
        Station station = new Station("Estação Teste", 12, "Lisboa");

        mockMvc.perform(post("/api/stations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(station)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Estação Teste"));
    }

    @Test
    void testGetAllStations() throws Exception {
        mockMvc.perform(get("/api/stations"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetStationById_NotFound() throws Exception {
        mockMvc.perform(get("/api/stations/999"))
                .andExpect(status().isNotFound());
    }
}