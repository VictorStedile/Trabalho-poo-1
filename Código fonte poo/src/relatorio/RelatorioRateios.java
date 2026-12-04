package relatorio;
import dto.ResultadoRelatorioDTO;
import java.time.LocalDate;
import java.sql.SQLException;
public class RelatorioRateios extends RelatorioFinanceiro {
    public RelatorioRateios(LocalDate inicio,LocalDate fim) {
        super(inicio,fim);
    }
    @Override
    public ResultadoRelatorioDTO gerarRelatorio() throws SQLException {
        return dao.rateios(dataInicio, dataFim);
    }
}
