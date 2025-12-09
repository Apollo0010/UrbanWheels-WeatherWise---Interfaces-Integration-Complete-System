package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;

public class UtilizadorRDG {

    private int id_utilizador;
    private String nome;

    // Construtor vazio
    public UtilizadorRDG() {}

    // Construtor com dados
    public UtilizadorRDG(int id_utilizador, String nome) {
        this.id_utilizador = id_utilizador;
        this.nome = nome;
    }

    // Getters e Setters
    public int getId_utilizador() {
        return id_utilizador;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Procura um utilizador pelo nome.
     * Se não for encontrado, devolve null.
     */
    public static UtilizadorRDG findByNome(String nome) throws SQLException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do utilizador não pode ser vazio");
        }

        String sql = "SELECT * FROM utilizador WHERE nome = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome);

            try (ResultSet resultSet = pstmt.executeQuery()) {
                if (resultSet.next()) {
                    return new UtilizadorRDG(
                        resultSet.getInt("id_utilizador"),
                        resultSet.getString("nome")
                    );
                }
            }
        }
        return null;
    }
}
