package pt.ul.fc.css.weatherwise;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import pt.ul.fc.css.weatherwise.business.ConsultarPrevisaoAtualTS;

public class ConsultarPrevisaoAtualTSTest {

    @Test
    public void testPrevisaoExistente() throws Exception {
        ConsultarPrevisaoAtualTS ts = new ConsultarPrevisaoAtualTS();
        String resultado = ts.executar("Rodrigo", "Lisboa");
        assertNotNull(resultado);
        assertTrue(resultado.contains("Sol") || resultado.contains("Chuva"));
    }

    @Test
    public void testLocalidadeInexistente() {
        ConsultarPrevisaoAtualTS ts = new ConsultarPrevisaoAtualTS();
        assertThrows(Exception.class, () -> ts.executar("Rodrigo", "Atlantida"));
    }

    @Test
    public void testNomeVazio() {
        ConsultarPrevisaoAtualTS ts = new ConsultarPrevisaoAtualTS();
        assertThrows(IllegalArgumentException.class, () -> ts.executar("Rodrigo", ""));
    }
}
