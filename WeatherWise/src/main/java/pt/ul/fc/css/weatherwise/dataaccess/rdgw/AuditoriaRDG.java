package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;

public class AuditoriaRDG {

    private int id_auditoria;
    private Timestamp data_hora;
    private int id_utilizador;
    private int id_localidade;

    // Construtor vazio
    public AuditoriaRDG() {}

    // Construtor completo
    public AuditoriaRDG(int id_auditoria, Timestamp data_hora, int id_utilizador, int id_localidade) {
        this.id_auditoria = id_auditoria;
        this.data_hora = data_hora;
        this.id_utilizador = id_utilizador;
        this.id_localidade = id_localidade;
    }

    // Getters
    public int getId_auditoria() { return id_auditoria; }
    public Timestamp getData_hora() { return data_hora; }
    public int getId_utilizador() { return id_utilizador; }
    public int getId_localidade() { return id_localidade; }

    // Setters
    public void setData_hora(Timestamp data_hora) { this.data_hora = data_hora; }
    public void setId_utilizador(int id_utilizador) { this.id_utilizador = id_utilizador; }
    public void setId_localidade(int id_localidade) { this.id_localidade = id_localidade; }

    /** Procura uma auditoria pelo ID */

    public static AuditoriaRDG findById(int id) throws SQLException {
        String sql = "SELECT * FROM auditoria WHERE id_auditoria = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new AuditoriaRDG(
                        rs.getInt("id_auditoria"),
                        rs.getTimestamp("data_hora"),
                        rs.getInt("id_utilizador"),
                        rs.getInt("id_localidade")
                    );
                }
            }
        }
        return null;
    }

    /** Insere um registo de auditoria */

    public void insert() throws SQLException {
        String sql = "INSERT INTO auditoria (data_hora, id_utilizador, id_localidade) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setTimestamp(1, data_hora != null ? data_hora : new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(2, id_utilizador);
            pstmt.setInt(3, id_localidade);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id_auditoria = rs.getInt(1);
                }
            }
        }
    }

    /** Lista todo o histórico de auditorias */
    
    public static java.util.List<String> listarHistorico() throws SQLException {
        String sql =
            "SELECT a.id_auditoria, a.data_hora, u.nome AS autor, l.nome AS localidade " +
            "FROM auditoria a " +
            "JOIN utilizador u ON u.id_utilizador = a.id_utilizador " +
            "JOIN localidade l ON l.id_localidade = a.id_localidade " +
            "ORDER BY a.data_hora DESC";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            java.util.ArrayList<String> resultado = new java.util.ArrayList<>();

            while (rs.next()) {
                int id = rs.getInt("id_auditoria");
                Timestamp dataHora = rs.getTimestamp("data_hora");
                String autor = rs.getString("autor");
                String localidade = rs.getString("localidade");
                resultado.add(String.format("%s | autor=%s | localidade=%s | id=%d",
                        dataHora, autor, localidade, id));
            }

            return resultado;
        }
    }

    /** Regista um evento de auditoria */
    public static void registarEvento(String autor, String nomeLocalidade) throws SQLException {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("Autor não pode ser vazio");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Garantir que o utilizador existe
            UtilizadorRDG utilizador = UtilizadorRDG.findByNome(autor);
            if (utilizador == null) {
                String insertUser = "INSERT INTO utilizador (nome) VALUES (?)";
                try (PreparedStatement ps = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, autor);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            utilizador = new UtilizadorRDG(rs.getInt(1), autor);
                        }
                    }
                }

                // Fallback: tentar recuperar o utilizador por nome se a inserção não devolveu chave
                if (utilizador == null) {
                    utilizador = UtilizadorRDG.findByNome(autor);
                }

                if (utilizador == null) {
                    throw new SQLException("Falha ao criar ou localizar o utilizador: " + autor);
                }
            }

            // Resolver localidade
            LocalidadeRDG localidade = null;
            if (nomeLocalidade != null && !nomeLocalidade.isBlank()) {
                localidade = LocalidadeRDG.findByNome(conn, nomeLocalidade);
            }
            if (localidade == null) {
                localidade = LocalidadeRDG.findByNome(conn, "Genérica");
            }

            // Inserir registo de auditoria
            String sqlAudit = "INSERT INTO auditoria (id_utilizador, id_localidade) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlAudit)) {
                ps.setInt(1, utilizador.getId_utilizador());
                ps.setInt(2, localidade.getId_localidade());
                ps.executeUpdate();
            }
        }
    }
}
