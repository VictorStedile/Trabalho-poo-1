package relatorio;
import dto.ResultadoRelatorioDTO;
import java.time.LocalDate;
import java.sql.SQLException;
public class RelatorioGastos extends RelatorioFinanceiro {
    private String periodo;
    public RelatorioGastos(LocalDate inicio,LocalDate fim,String periodo) {
        super(inicio,fim);
        this.periodo=periodo;
    }
    @Override
    public ResultadoRelatorioDTO gerarRelatorio() throws SQLException {
        return dao.gastos(dataInicio, dataFim, periodo);
    }
}
