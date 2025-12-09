package pt.ul.fc.css.weatherwise;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import pt.ul.fc.css.weatherwise.business.AtualizarPrevisaoHistoricaTS;
import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Statement;
import java.time.LocalDate;

public class AtualizarPrevisaoHistoricaTSTest {

  

    @Test
    @DisplayName("Deve criar nova previsão com sucesso")
    public void testCriarNovaPrevisao() throws Exception {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now().plusDays(10));
        
        String resultado = ts.executar("Rodrigo", "Viseu", data, 18.5, "Sol");
        
        assertNotNull(resultado, "Resultado não deve ser nulo");
        assertTrue(resultado.toLowerCase().contains("sucesso"), 
            "Deve conter 'sucesso'. Resultado: " + resultado);
        assertTrue(resultado.contains("Viseu"), 
            "Deve conter o nome da localidade. Resultado: " + resultado);
    }

    @Test
    @DisplayName("Deve atualizar previsão existente")
    public void testAtualizarPrevisaoExistente() throws Exception {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date hoje = Date.valueOf(LocalDate.now().plusDays(1));
        
        // Criar primeira previsão
        String resultado1 = ts.executar("APU", "Aveiro", hoje, 15.0, "Nublado");
        assertTrue(resultado1.toLowerCase().contains("sucesso"));
        
        // Atualizar a previsão
        String resultado2 = ts.executar("APU", "Aveiro", hoje, 16.5, "Chuva");
        assertTrue(resultado2.toLowerCase().contains("sucesso"), 
            "Deve atualizar com sucesso. Resultado: " + resultado2);
        assertTrue(resultado2.contains("Aveiro"));
    }

    @Test
    @DisplayName("Deve criar previsão para localidade nova")
    public void testCriarPrevisaoLocalidadeNova() throws Exception {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now().plusDays(15));
        
        String resultado = ts.executar("Diogo", "Guarda", data, 12.0, "Nublado");
        
        assertNotNull(resultado);
        assertTrue(resultado.toLowerCase().contains("sucesso"));
        assertTrue(resultado.contains("Guarda"));
    }

    @Test
    @DisplayName("Deve criar previsão histórica (data passada)")
    public void testCriarPrevisaoHistorica() throws Exception {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date passado = Date.valueOf(LocalDate.now().minusDays(30));
        
        String resultado = ts.executar("Rodrigo", "Évora", passado, 22.0, "Sol");
        
        assertNotNull(resultado);
        assertTrue(resultado.toLowerCase().contains("sucesso"));
        assertTrue(resultado.contains("Évora"));
    }

    @Test
    @DisplayName("Deve rejeitar localidade vazia")
    public void testLocalidadeVazia() {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now());
        
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> ts.executar("Rodrigo", "", data, 20.0, "Sol"));
        
        assertTrue(exception.getMessage().toLowerCase().contains("localidade") || 
                   exception.getMessage().toLowerCase().contains("vazio"));
    }

    @Test
    @DisplayName("Deve rejeitar localidade null")
    public void testLocalidadeNull() {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now());
        
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> ts.executar("APU", null, data, 20.0, "Sol"));
        
        assertTrue(exception.getMessage().toLowerCase().contains("localidade") || 
                   exception.getMessage().toLowerCase().contains("vazio"));
    }

    @Test
    @DisplayName("Deve rejeitar data nula")
    public void testDataNula() {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> ts.executar("Diogo", "Braga", null, 14.0, "Nublado"));
        
        assertTrue(exception.getMessage().toLowerCase().contains("data") || 
                   exception.getMessage().toLowerCase().contains("nula"));
    }

    @Test
    @DisplayName("Deve rejeitar condição vazia")
    public void testCondicaoVazia() {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now());
        
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> ts.executar("Rodrigo", "Coimbra", data, 19.0, ""));
        
        assertTrue(exception.getMessage().toLowerCase().contains("condi") || 
                   exception.getMessage().toLowerCase().contains("vazia"));
    }

    @Test
    @DisplayName("Deve rejeitar condição null")
    public void testCondicaoNull() {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now());
        
        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> ts.executar("APU", "Coimbra", data, 19.0, null));
        
        assertTrue(exception.getMessage().toLowerCase().contains("condi") || 
                   exception.getMessage().toLowerCase().contains("vazia"));
    }

    @Test
    @DisplayName("Deve aceitar temperatura negativa")
    public void testTemperaturaNegativa() throws Exception {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now().plusDays(50));
        
        String resultado = ts.executar("Diogo", "Bragança", data, -5.0, "Neve");
        
        assertNotNull(resultado);
        assertTrue(resultado.toLowerCase().contains("sucesso"));
        assertTrue(resultado.contains("Bragança"));
    }

    @Test
    @DisplayName("Deve aceitar temperatura alta")
    public void testTemperaturaAlta() throws Exception {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now().plusDays(60));
        
        String resultado = ts.executar("Rodrigo", "Beja", data, 42.0, "Muito Sol");
        
        assertNotNull(resultado);
        assertTrue(resultado.toLowerCase().contains("sucesso"));
        assertTrue(resultado.contains("Beja"));
    }

    @Test
    @DisplayName("Deve permitir múltiplas atualizações")
    public void testMultiplasAtualizacoes() throws Exception {
        AtualizarPrevisaoHistoricaTS ts = new AtualizarPrevisaoHistoricaTS();
        Date data = Date.valueOf(LocalDate.now().plusDays(70));
        
        // Primeira operação (criar)
        String resultado1 = ts.executar("APU", "Setúbal", data, 20.0, "Sol");
        assertNotNull(resultado1);
        assertTrue(resultado1.toLowerCase().contains("sucesso"));
        
        // Segunda operação (atualizar)
        String resultado2 = ts.executar("Rodrigo", "Setúbal", data, 22.0, "Muito Sol");
        assertNotNull(resultado2);
        assertTrue(resultado2.toLowerCase().contains("sucesso"));
        
        // Terceira operação (atualizar novamente)
        String resultado3 = ts.executar("Diogo", "Setúbal", data, 21.0, "Nublado");
        assertNotNull(resultado3);
        assertTrue(resultado3.toLowerCase().contains("sucesso"));
    }
}