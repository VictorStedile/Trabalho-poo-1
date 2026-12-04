package relatorio;
import dao.RelatorioDAO;
import dto.ResultadoRelatorioDTO;
import java.time.LocalDate;
import java.sql.SQLException;

public abstract class RelatorioFinanceiro {
    protected LocalDate dataInicio;
    protected LocalDate dataFim;
    protected LocalDate dataGeracao = LocalDate.now();
    protected RelatorioDAO dao = new RelatorioDAO();
    public RelatorioFinanceiro(LocalDate inicio, LocalDate fim) {
        dataInicio = inicio;
        dataFim = fim;
    }
    public abstract ResultadoRelatorioDTO gerarRelatorio() throws SQLException;
}
