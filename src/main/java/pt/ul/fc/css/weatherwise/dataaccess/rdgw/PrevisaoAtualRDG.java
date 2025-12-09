package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;

public class PrevisaoAtualRDG {

    public static String getPrevisaoAtual(String nomeLocalidade) throws SQLException {
        String sql = """
            SELECT p.condicao, p.temperatura
            FROM previsao p
            JOIN localidade l ON p.id_localidade = l.id_localidade
            WHERE l.nome = ? AND p.data_registo = CURRENT_DATE
        """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomeLocalidade);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String condicao = rs.getString("condicao");
                    double temperatura = rs.getDouble("temperatura");
                    return condicao + " (" + temperatura + "°C)";
                } else {
                    return "Sem dados disponíveis para hoje.";
                }
            }
        }
    }
}
