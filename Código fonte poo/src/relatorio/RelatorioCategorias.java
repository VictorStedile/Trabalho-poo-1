package relatorio;
import dto.ResultadoRelatorioDTO;
import java.time.LocalDate;
import java.sql.SQLException;
public class RelatorioCategorias extends RelatorioFinanceiro {
    public RelatorioCategorias(LocalDate inicio,LocalDate fim) {
        super(inicio,fim);
    }
    @Override
    public ResultadoRelatorioDTO gerarRelatorio() throws SQLException {
        return dao.categorias(dataInicio, dataFim);
    }
}
