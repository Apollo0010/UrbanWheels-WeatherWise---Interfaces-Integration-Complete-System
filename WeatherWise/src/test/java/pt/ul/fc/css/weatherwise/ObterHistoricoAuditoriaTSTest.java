package pt.ul.fc.css.weatherwise;

import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import pt.ul.fc.css.weatherwise.business.ObterHistoricoAuditoriaTS;
import pt.ul.fc.css.weatherwise.service.WeatherWiseService;

public class ObterHistoricoAuditoriaTSTest {

    /**
     * Verifica que o histórico global não vem vazio quando o caso C é executado.
     */
    @Test
    public void testHistoricoGeralNaoVazio_TS() throws Exception {
        ObterHistoricoAuditoriaTS ts = new ObterHistoricoAuditoriaTS();
        List<String> resultado = ts.executar("Rodrigo");

        assertNotNull(resultado, "A lista de histórico não deve ser null");
        assertFalse(resultado.isEmpty(), "Deverá existir pelo menos um registo no histórico");
    }

    /**
     * Garante que, no TS, um autor vazio/null provoca IllegalArgumentException.
     */
    @Test
    public void testAutorVazio_TS() {
        ObterHistoricoAuditoriaTS ts = new ObterHistoricoAuditoriaTS();

        assertThrows(IllegalArgumentException.class, () -> ts.executar(""),
            "Deverá lançar IllegalArgumentException quando o autor é vazio");
        assertThrows(IllegalArgumentException.class, () -> ts.executar("   "),
            "Deverá lançar IllegalArgumentException quando o autor é só espaços");
        assertThrows(IllegalArgumentException.class, () -> ts.executar(null),
            "Deverá lançar IllegalArgumentException quando o autor é null");
    }

    /**
     * Confere que cada linha do histórico segue o formato combinado:
     * "<timestamp> | autor=<nome> | localidade=<nome> | id=<num>"
     * e que é um timestamp válido.
     */

    @Test
    public void testFormatoLinhaHistorico_TS() throws Exception {
        ObterHistoricoAuditoriaTS ts = new ObterHistoricoAuditoriaTS();
        List<String> resultado = ts.executar("Rodrigo");

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());

        String linha = resultado.get(0);
        assertTrue(linha.contains(" | autor="), "Cada linha deve conter ' | autor='");
        assertTrue(linha.contains(" | localidade="), "Cada linha deve conter ' | localidade='");
        assertTrue(linha.contains(" | id="), "Cada linha deve conter ' | id='");
        assertDoesNotThrow(() -> parseTimestampPrefix(linha), "O prefixo deve ser um timestamp válido");
    }

    /**
     * Se existirem pelo menos dois registos, verifica que a lista vem ordenada por data/hora descendente (mais recente primeiro).
     */
    @Test
    public void testOrdenacaoDescQuandoExistemPeloMenosDoisRegistos_TS() throws Exception {
        ObterHistoricoAuditoriaTS ts = new ObterHistoricoAuditoriaTS();
        List<String> resultado = ts.executar("Rodrigo");

        if (resultado.size() >= 2) {
            Timestamp t1 = parseTimestampPrefix(resultado.get(0));
            Timestamp t2 = parseTimestampPrefix(resultado.get(1));
            assertTrue(!t1.before(t2), "Histórico deve vir ordenado por data_hora DESC");
        } else {
            // Caso borde: com 0/1 registo não dá para validar ordenação, mas não deve falhar.
            assertTrue(resultado.isEmpty() || resultado.size() == 1);
        }
    }

    /**
     * Executa o TS duas vezes com autores diferentes e confirma que o histórico se mantém ou aumenta
     * (porque cada execução regista a sua própria auditoria).
     */
    @Test
    public void testChamadaConsecutivaAumentaOuMantemHistorico_TS() throws Exception {
        ObterHistoricoAuditoriaTS ts = new ObterHistoricoAuditoriaTS();

        List<String> primeira = ts.executar("Auditor1");
        List<String> segunda  = ts.executar("Auditor2");

        assertNotNull(primeira);
        assertNotNull(segunda);
        assertFalse(segunda.isEmpty());

        assertTrue(segunda.size() >= primeira.size(),
            "Após nova execução, o histórico deve manter ou aumentar o número de linhas");
    }

    /**
     * Verifica que o Service devolve o cabeçalho correto e linhas formatadas.
     */
    @Test
    public void testServiceObterHistoricoAuditoriaComParametroIgnorado() {
        WeatherWiseService svc = new WeatherWiseService();
        String out = svc.obterHistoricoAuditoria("Rodrigo", "UtilizadorIgnorado");

        assertNotNull(out);
        assertTrue(out.startsWith("Histórico de Auditoria (global):"),
            "Deve começar pelo cabeçalho do histórico global");
        assertTrue(out.contains("autor="), "Saída deverá listar entradas com 'autor='");
        assertTrue(out.contains("localidade="), "Saída deverá listar entradas com 'localidade='");
        assertTrue(out.contains("id="), "Saída deverá listar entradas com 'id='");
    }

    /**
     * Garante que trata a validação do autor
     */
    @Test
    public void testServiceAutorVazioDeveDarErroValidacao() {
        WeatherWiseService svc = new WeatherWiseService();

        String out1 = svc.obterHistoricoAuditoria("", "Ignorado");
        assertTrue(out1.startsWith("Erro de validação:"),
            "Autor vazio deve devolver mensagem de validação");

        String out2 = svc.obterHistoricoAuditoria("   ", "Ignorado");
        assertTrue(out2.startsWith("Erro de validação:"),
            "Autor com espaços deve devolver mensagem de validação");
    }


    private Timestamp parseTimestampPrefix(String linha) {
        // Espera "<timestamp> | ..." — apanha tudo até ao primeiro " |"
        int sep = linha.indexOf(" |");
        assertTrue(sep > 0, "Linha deve conter ' | ' após o timestamp");
        String tsStr = linha.substring(0, sep).replace('T', ' ');
        return Timestamp.valueOf(tsStr);
    }
}
