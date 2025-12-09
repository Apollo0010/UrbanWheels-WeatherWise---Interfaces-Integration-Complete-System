package pt.ul.fc.css.weatherwise.business;

import java.sql.*;
import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.AuditoriaRDG;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.LocalidadeRDG;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.UtilizadorRDG;

/**
 * Caso D: Estimar previsão futura com base no histórico de N dias.
*/
public class EstimarPrevisaoFuturaTS {

    /**
     * Executa a estimativa da previsão futura e regista o evento.
     *
     * @param nomeUtilizador nome do utilizador que fez a consulta
     * @param nomeLocalidade nome da localidade
     * @param nDias número de dias de histórico a considerar
     * @return descrição textual da previsão estimada
     * @throws SQLException se ocorrer erro na base de dados
     * @throws IllegalArgumentException se parâmetros forem inválidos
     */
    public String executar(String nomeUtilizador, String nomeLocalidade, int nDias)
            throws SQLException, IllegalArgumentException {

        // Validações
        if (nomeUtilizador == null || nomeUtilizador.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do utilizador não pode ser vazio");
        }
        if (nomeLocalidade == null || nomeLocalidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome da localidade não pode ser vazio");
        }
        if (nDias <= 0) {
            throw new IllegalArgumentException("Número de dias deve ser positivo");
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

            String sql = """
                SELECT condicao, COUNT(*) AS freq
                FROM previsao
                WHERE id_localidade = ?
                  AND data_registo >= CURRENT_DATE - (? * INTERVAL '1 day')
                GROUP BY condicao
                ORDER BY freq DESC
                LIMIT 1
            """;

            String resultado;

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, localidade.getId_localidade());
                stmt.setInt(2, nDias);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String condicao = rs.getString("condicao");
                        resultado = String.format("Previsão estimada para %s: %s", nomeLocalidade, condicao);
                    } else {
                        conn.rollback();
                        throw new IllegalArgumentException(
                            "Sem dados suficientes para estimar previsão de " + nomeLocalidade);
                    }
                }
            }

            try {
                AuditoriaRDG auditoria = new AuditoriaRDG();
                auditoria.setData_hora(new Timestamp(System.currentTimeMillis()));
                auditoria.setId_utilizador(utilizador.getId_utilizador());
                auditoria.setId_localidade(localidade.getId_localidade());
                auditoria.insert();
            } catch (Exception e) {
                System.err.println("falha ao registar auditoria: " + e.getMessage());
            }

            conn.commit();
            return resultado;
        }
    }

    /**
     * Versão simplificada (para testes automáticos ou uso interno)
     * Assume que o autor é "Sistema".
     */
    public String executar(String nomeLocalidade, int nDias)
            throws SQLException, IllegalArgumentException {
        return executar("Sistema", nomeLocalidade, nDias);
    }
}
