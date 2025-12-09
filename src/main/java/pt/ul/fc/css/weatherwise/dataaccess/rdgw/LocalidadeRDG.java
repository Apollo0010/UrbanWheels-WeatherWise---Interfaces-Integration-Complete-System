package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LocalidadeRDG {
    private int id_localidade;
    private String nome;
    private double latitude;
    private double longitude;

    // Construtor vazio
    public LocalidadeRDG() {}

    // Construtor com dados
    public LocalidadeRDG(int id_localidade, String nome, double latitude, double longitude) {
        this.id_localidade = id_localidade;
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters e Setters
    public int getId_localidade() {
        return id_localidade;
    }

    public void setId_localidade(int id_localidade) {
        this.id_localidade = id_localidade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    // Métodos de persistência

    /**
     * Busca uma localidade pelo nome
     */
    public static LocalidadeRDG findByNome(Connection conn, String nome) throws SQLException {
        String sql = "SELECT * FROM localidade WHERE nome = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nome);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new LocalidadeRDG(
                        rs.getInt("id_localidade"),
                        rs.getString("nome"),
                        rs.getDouble("latitude"),
                        rs.getDouble("longitude")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Insere uma nova localidade
     */
    public void insert(Connection conn) throws SQLException {
        String sql = "INSERT INTO localidade (nome, latitude, longitude) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, nome);
            pstmt.setDouble(2, latitude);
            pstmt.setDouble(3, longitude);
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id_localidade = rs.getInt(1);
                }
            }
        }
    }
}