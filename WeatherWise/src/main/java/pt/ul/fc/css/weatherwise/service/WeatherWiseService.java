package pt.ul.fc.css.weatherwise.service;

import java.sql.Date;
import java.util.List;

import pt.ul.fc.css.weatherwise.business.AtualizarPrevisaoHistoricaTS;
import pt.ul.fc.css.weatherwise.business.ConsultarPrevisaoAtualTS;
import pt.ul.fc.css.weatherwise.business.EstimarPrevisaoFuturaTS;
import pt.ul.fc.css.weatherwise.business.ObterHistoricoAuditoriaTS;

/**
 * Camada de Serviço do sistema WeatherWise.
 *
 * Responsável por orquestrar os casos de uso (Transaction Scripts)
 * e gerir o fluxo de execução, tratamento de exceções e mensagens.
 *
 * Inclui o registo do autor de cada consulta em todos os casos de uso.
 */
public class WeatherWiseService {

    /**
     * Caso de Uso A: Consultar previsão atual.
     *
     * @param autor nome de quem executa a consulta
     * @param nomeLocalidade nome da localidade
     * @return texto com a previsão atual ou mensagem de erro
     */
    public String consultarPrevisaoAtual(String autor, String nomeLocalidade) {
        try {
            ConsultarPrevisaoAtualTS casoA = new ConsultarPrevisaoAtualTS();
            String previsao = casoA.executar(autor, nomeLocalidade);
            return "Previsão atual para " + nomeLocalidade + ": " + previsao;
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro ao consultar previsão: " + e.getMessage();
        }
    }

    /**
     * Caso de Uso B: Atualizar/criar previsão histórica.
     *
     * @param autor nome de quem executa a operação
     * @param nomeLocalidade nome da localidade
     * @param data data da previsão
     * @param temperatura valor da temperatura
     * @param condicao condição climática
     * @return mensagem indicando se foi criada ou atualizada
     */
    public String atualizarPrevisaoHistorica(String autor, String nomeLocalidade, Date data,
                                            double temperatura, String condicao) {
        try {
            AtualizarPrevisaoHistoricaTS casoB = new AtualizarPrevisaoHistoricaTS();
            return casoB.executar(autor, nomeLocalidade, data, temperatura, condicao);
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro ao atualizar previsão histórica: " + e.getMessage();
        }
    }

    /**
     * Caso de Uso C: Obter histórico de auditoria (GLOBAL).
     * <p>
     * Mantida a assinatura com {@code nomeUtilizador} para compatibilidade,
     * mas o parâmetro é ignorado. O resultado é SEMPRE o histórico completo,
     * em ordem decrescente de data/hora.
     *
     * @param autor nome de quem executa a consulta (é auditado)
     * @param nomeUtilizador (IGNORADO) – apenas para compatibilidade
     * @return texto formatado com o histórico global ou mensagem de erro
     */
    public String obterHistoricoAuditoria(String autor, String nomeUtilizador) {
        try {
            ObterHistoricoAuditoriaTS casoC = new ObterHistoricoAuditoriaTS();
            List<String> linhas = casoC.executar(autor);

            if (linhas.isEmpty()) {
                return "Não existem registos de auditoria.";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Histórico de Auditoria (global):\n");
            for (String s : linhas) {
                sb.append("- ").append(s).append("\n");
            }
            return sb.toString();

        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro ao obter histórico de auditoria: " + e.getMessage();
        }
    }

    /**
     * (Opcional) Caso de Uso C: Obter histórico de auditoria (GLOBAL) – nova API.
     * Igual ao método acima mas sem o parâmetro obsoleto.
     *
     * @param autor nome de quem executa a consulta (é auditado)
     * @return texto formatado com o histórico global ou mensagem de erro
     */
    public String obterHistoricoAuditoria(String autor) {
        try {
            ObterHistoricoAuditoriaTS casoC = new ObterHistoricoAuditoriaTS();
            List<String> linhas = casoC.executar(autor);

            if (linhas.isEmpty()) {
                return "Não existem registos de auditoria.";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Histórico de Auditoria (global):\n");
            for (String s : linhas) {
                sb.append("- ").append(s).append("\n");
            }
            return sb.toString();

        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro ao obter histórico de auditoria: " + e.getMessage();
        }
    }

    /**
     * Caso de Uso D: Estimar previsão futura com base nos últimos N dias.
     *
     * @param autor nome de quem executa a consulta
     * @param nomeLocalidade nome da localidade
     * @param nDias número de dias de histórico a considerar
     * @return texto com a previsão estimada ou mensagem de erro
     */
    public String estimarPrevisaoFutura(String autor, String nomeLocalidade, int nDias) {
        try {
            EstimarPrevisaoFuturaTS casoD = new EstimarPrevisaoFuturaTS();
            return casoD.executar(autor, nomeLocalidade, nDias);
        } catch (IllegalArgumentException e) {
            return "Erro de validação: " + e.getMessage();
        } catch (Exception e) {
            return "Erro ao estimar previsão: " + e.getMessage();
        }
    }
}
