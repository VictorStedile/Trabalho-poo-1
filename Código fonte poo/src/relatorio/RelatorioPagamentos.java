package relatorio;
import dto.ResultadoRelatorioDTO;
import java.time.LocalDate;
import java.sql.SQLException;
public class RelatorioPagamentos extends RelatorioFinanceiro {
    private final boolean noPrazo;
    public RelatorioPagamentos(LocalDate inicio,LocalDate fim,boolean noPrazo) {
        super(inicio,fim);
        this.noPrazo=noPrazo;
    }
    @Override
    public ResultadoRelatorioDTO gerarRelatorio() throws SQLException {
        return dao.pagamentos(dataInicio, dataFim, noPrazo);
    }
}
