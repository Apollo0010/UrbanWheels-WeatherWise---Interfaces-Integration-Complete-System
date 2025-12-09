package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;



public class PrevisaoRDG{
    private int id_previsao;
    private Date data_registo;
    private double temperatura;
    private String condicao;
    private int id_localidade;

    // Construtor vazio
    public PrevisaoRDG() {}

    // Construtor com dados
    public PrevisaoRDG(int id_previsao, Date data_registo, double temperatura, String condicao, int id_localidade) {
        this.id_previsao = id_previsao;
        this.data_registo = data_registo;
        this.temperatura = temperatura;
        this.condicao = condicao;
        this.id_localidade = id_localidade;
    }

    // Getters e Setters
    public int getId_previsao() {
        return id_previsao;
    }

    public void setId_previsao(int id_previsao) {
        this.id_previsao = id_previsao;
    }

    public Date getData_registo() {
        return data_registo;
    }

    public void setData_registo(Date data_registo) {
        this.data_registo = data_registo;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public String getCondicao() {
        return condicao;
    }

    public void setCondicao(String condicao) {
        this.condicao = condicao;
    }

    public int getId_localidade() {
        return id_localidade;
    }

    public void setId_localidade(int id_localidade) {
        this.id_localidade = id_localidade;
    }

    // Métodos de persistência
    
    /**
     * Insere uma nova previsão na base de dados
     */
    public void insert(Connection conn) throws SQLException {
        String sql = "INSERT INTO previsao (data_registo, temperatura, condicao, id_localidade) " + "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setDate(1, data_registo);
            pstmt.setDouble(2, temperatura);
            pstmt.setString(3, condicao);
            pstmt.setInt(4, id_localidade);
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id_previsao = rs.getInt(1);
                }
            }
        }
    }

    /**
     * Atualiza uma previsão existente
     */
    public void update(Connection conn) throws SQLException {
        String sql = "UPDATE previsao SET temperatura = ?, condicao = ? " + "WHERE data_registo = ? AND id_localidade = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, temperatura);
            pstmt.setString(2, condicao);
            pstmt.setDate(3, data_registo);
            pstmt.setInt(4, id_localidade);
            
            pstmt.executeUpdate();
        }
    }

    /**
     * Verifica se já existe uma previsão para a data e localidade
     */
    public static PrevisaoRDG findByDataAndLocalidade(Connection conn, Date data, int idLocalidade) 
            throws SQLException {
        String sql = "SELECT * FROM previsao WHERE data_registo = ? AND id_localidade = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, data);
            pstmt.setInt(2, idLocalidade);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new PrevisaoRDG(
                        rs.getInt("id_previsao"),
                        rs.getDate("data_registo"),
                        rs.getDouble("temperatura"),
                        rs.getString("condicao"),
                        rs.getInt("id_localidade")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Deleta uma previsão
     */
    public void delete(Connection conn) throws SQLException {
        String sql = "DELETE FROM previsao WHERE id_previsao = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id_previsao);
            pstmt.executeUpdate();
        }
    }

}