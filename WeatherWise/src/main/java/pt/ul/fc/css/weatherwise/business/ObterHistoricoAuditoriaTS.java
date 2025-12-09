package pt.ul.fc.css.weatherwise.business;

import java.sql.SQLException;
import java.util.List;

import pt.ul.fc.css.weatherwise.dataaccess.rdgw.AuditoriaRDG;

/**
 * Caso de Uso C: Obter histórico de auditoria de consultas (GLOBAL).
 * Lista todas as consultas realizadas ao sistema, com autor, localidade e data/hora.
 */
public class ObterHistoricoAuditoriaTS {

    /**
     * Executa o caso de uso C (listar histórico completo).
     *
     * @param autor nome de quem está a executar a consulta (é auditado)
     * @return lista de registos de auditoria formatados
     * @throws Exception se ocorrer erro de BD/validação
     */
    public List<String> executar(String autor) throws Exception {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("Autor não pode ser vazio");
        }

        // Registar o evento de auditoria para o próprio pedido
        try {
            AuditoriaRDG.registarEvento(autor, null);
        } catch (SQLException e) {
            System.err.println("Aviso: falha ao registar evento de auditoria: " + e.getMessage());
        }

        // Devolver TODO o histórico de auditorias
        return AuditoriaRDG.listarHistorico();
    }
}
