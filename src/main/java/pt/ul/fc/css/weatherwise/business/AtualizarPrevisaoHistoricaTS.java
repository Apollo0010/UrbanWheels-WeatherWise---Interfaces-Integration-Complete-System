package pt.ul.fc.css.weatherwise.business;


import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.AuditoriaRDG;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.LocalidadeRDG;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.PrevisaoRDG;

public class AtualizarPrevisaoHistoricaTS {

    /**
     * Executa o caso de uso B: Atualizar/criar previsão histórica
     *
     * @param nomeLocalidade Nome da localidade
     * @param data Data da previsão (formato: yyyy-MM-dd)
     * @param temperatura Temperatura em graus Celsius
     * @param condicao Condição climática (ex: "Sol", "Chuva", "Trovoada")
     * @return Mensagem indicando se foi criada ou atualizada
     * @throws SQLException Se houver erro na base de dados
     */
    public String executar(String autor, String nomeLocalidade, Date data, double temperatura, String condicao) 
            throws SQLException {
        
        // Validações
        if (nomeLocalidade == null || nomeLocalidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome da localidade não pode ser vazio");
        }
        if (data == null) {
            throw new IllegalArgumentException("Data não pode ser nula");
        }
        if (condicao == null || condicao.trim().isEmpty()) {
            throw new IllegalArgumentException("Condição climática não pode ser vazia");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Iniciar transação
            
            // 1. Buscar ou criar a localidade
            LocalidadeRDG localidade = LocalidadeRDG.findByNome(conn, nomeLocalidade);
            
            if (localidade == null) {
                // Se a localidade não existe, criar uma nova (com coordenadas default)
                localidade = new LocalidadeRDG();
                localidade.setNome(nomeLocalidade);
                localidade.setLatitude(0.0); // Coordenadas default
                localidade.setLongitude(0.0);
                localidade.insert(conn);
            }
            
            // 2. Verificar se já existe previsão para esta data e localidade
            PrevisaoRDG previsaoExistente = PrevisaoRDG.findByDataAndLocalidade(
                conn, data, localidade.getId_localidade());
            
            String resultado;
            
            if (previsaoExistente != null) {
                // Atualizar previsão existente
                previsaoExistente.setTemperatura(temperatura);
                previsaoExistente.setCondicao(condicao);
                previsaoExistente.update(conn);
                resultado = "Previsão atualizada com sucesso para " + nomeLocalidade + " na data " + data;
            } else {
                // Criar nova previsão
                PrevisaoRDG novaPrevisao = new PrevisaoRDG();
                novaPrevisao.setData_registo(data);
                novaPrevisao.setTemperatura(temperatura);
                novaPrevisao.setCondicao(condicao);
                novaPrevisao.setId_localidade(localidade.getId_localidade());
                novaPrevisao.insert(conn);
                resultado = "Previsão criada com sucesso para " + nomeLocalidade + " na data " + data;
            }
            
            conn.commit(); // Confirmar transação
            AuditoriaRDG.registarEvento(autor, nomeLocalidade);
            return resultado;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Reverter em caso de erro
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}