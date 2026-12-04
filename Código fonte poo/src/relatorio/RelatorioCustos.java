package relatorio;
import dto.ResultadoRelatorioDTO;
import java.time.LocalDate;
import java.sql.SQLException;
public class RelatorioCustos extends RelatorioFinanceiro {
    private final boolean porConta;
    public RelatorioCustos(LocalDate inicio,LocalDate fim,boolean porConta) {
        super(inicio,fim);
        this.porConta=porConta;
    }
    @Override
    public ResultadoRelatorioDTO gerarRelatorio() throws SQLException {
        return dao.custos(dataInicio, dataFim, porConta);
    }
}
