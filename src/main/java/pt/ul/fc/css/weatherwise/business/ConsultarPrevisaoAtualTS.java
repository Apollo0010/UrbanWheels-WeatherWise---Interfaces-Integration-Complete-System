package pt.ul.fc.css.weatherwise.business;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;

import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.AuditoriaRDG;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.LocalidadeRDG;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.PrevisaoAtualRDG;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.UtilizadorRDG;

/**
 * Caso de Uso A: Consultar Previsão Atual
*/
public class ConsultarPrevisaoAtualTS {

    /**
     * Executa a consulta de previsão atual e regista o evento na auditoria.
     *
     * @param nomeUtilizador nome do utilizador que fez a consulta
     * @param nomeLocalidade nome da localidade a consultar
     * @return String com a previsão atual formatada
     * @throws IllegalArgumentException se parâmetros forem inválidos
     * @throws SQLException se ocorrer erro na base de dados
     */
    public String executar(String nomeUtilizador, String nomeLocalidade)
            throws SQLException, IllegalArgumentException {

        if (nomeUtilizador == null || nomeUtilizador.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do utilizador não pode ser vazio");
        }
        if (nomeLocalidade == null || nomeLocalidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome da localidade não pode ser vazio");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            UtilizadorRDG utilizador = UtilizadorRDG.findByNome(nomeUtilizador);
            if (utilizador == null) {
                conn.rollback();
                throw new IllegalArgumentException("Utilizador não encontrado: " + nomeUtilizador);
            }

            LocalidadeRDG localidade = LocalidadeRDG.findByNome(conn, nomeLocalidade);
            if (localidade == null) {
                conn.rollback();
                throw new IllegalArgumentException("Localidade não encontrada: " + nomeLocalidade);
            }

            String previsao = PrevisaoAtualRDG.getPrevisaoAtual(nomeLocalidade);
            if (previsao == null || previsao.startsWith("Sem dados")) {
                conn.rollback();
                throw new IllegalArgumentException("Sem dados de previsão disponíveis para " + nomeLocalidade);
            }

            try {
                AuditoriaRDG auditoria = new AuditoriaRDG();
                auditoria.setData_hora(new Timestamp(System.currentTimeMillis()));
                auditoria.setId_utilizador(utilizador.getId_utilizador());
                auditoria.setId_localidade(localidade.getId_localidade());
                auditoria.insert();
            } catch (Exception e) {
                System.err.println("⚠️  Aviso: falha ao registar auditoria -> " + e.getMessage());
            }

            conn.commit();

            return String.format("Previsão atual para %s: %s", nomeLocalidade, previsao);
        }
    }

    public String executar(String nomeLocalidade) throws SQLException {
        return executar("Sistema", nomeLocalidade);
    }
}
