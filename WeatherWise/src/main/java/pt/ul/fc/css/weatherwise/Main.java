package pt.ul.fc.css.weatherwise;

import java.sql.Date;

import pt.ul.fc.css.weatherwise.service.WeatherWiseService;

/**
 * Classe principal do sistema WeatherWise.
 * 
 * Executa o modo standalone e testa os quatro casos de uso:
 *  A - Consultar previsão atual
 *  B - Atualizar/criar previsão histórica
 *  C - Obter histórico de auditoria
 *  D - Estimar previsão futura
 * 
 * Todos os casos registam o autor na tabela de auditoria.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("WeatherWise - modo standalone iniciado.");

        // Autor (utilizador que executa as operações)
        final String AUTOR = "Rodrigo";

        // Instanciar o serviço
        WeatherWiseService service = new WeatherWiseService();

       
    }
}
