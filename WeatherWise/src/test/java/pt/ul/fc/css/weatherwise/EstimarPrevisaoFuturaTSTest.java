package pt.ul.fc.css.weatherwise;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import pt.ul.fc.css.weatherwise.business.EstimarPrevisaoFuturaTS;

public class EstimarPrevisaoFuturaTSTest {

    @Test
    public void testPrevisaoNormal() throws Exception {
        EstimarPrevisaoFuturaTS ts = new EstimarPrevisaoFuturaTS();
        String resultado = ts.executar("Rodrigo", "Lisboa", 5);
        assertNotNull(resultado);
        assertTrue(resultado.contains("Previsão estimada"));
    }

    @Test
    public void testNumeroDiasInvalido() {
        EstimarPrevisaoFuturaTS ts = new EstimarPrevisaoFuturaTS();
        assertThrows(IllegalArgumentException.class, () -> ts.executar("Rodrigo", "Lisboa", 0));
    }

    @Test
    public void testNomeLocalidadeVazio() {
        EstimarPrevisaoFuturaTS ts = new EstimarPrevisaoFuturaTS();
        assertThrows(IllegalArgumentException.class, () -> ts.executar("Rodrigo", "", 5));
    }

    @Test
    public void testLocalidadeInexistente() {
        EstimarPrevisaoFuturaTS ts = new EstimarPrevisaoFuturaTS();
        assertThrows(IllegalArgumentException.class, () -> ts.executar("Rodrigo", "Atlantida", 5));
    }
}
