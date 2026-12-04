package bo;
import dto.ResultadoRelatorioDTO;
import relatorio.*;
import java.time.LocalDate;
import java.sql.SQLException;

public class RelatorioBO {
    public ResultadoRelatorioDTO gerarRelatorio(int tipo, LocalDate a, LocalDate b) throws SQLException {
        if (a == null || b == null || a.isAfter(b)) {
            throw new IllegalArgumentException("Período inválido.");
        }
        RelatorioFinanceiro relatorio;
        switch (tipo) {
            case 0: relatorio = new RelatorioGastos(a, b, "diario"); break;
            case 1: relatorio = new RelatorioGastos(a, b, "mensal"); break;
            case 2: relatorio = new RelatorioGastos(a, b, "anual"); break;
            case 3: relatorio = new RelatorioPagamentos(a, b, true); break;
            case 4: relatorio = new RelatorioPagamentos(a, b, false); break;
            case 5: relatorio = new RelatorioCustos(a, b, false); break;
            case 6: relatorio = new RelatorioCustos(a, b, true); break;
            case 7: relatorio = new RelatorioCategorias(a, b); break;
            case 8: relatorio = new RelatorioRateios(a, b); break;
            default: throw new IllegalArgumentException("Tipo de relatório inválido.");
        }
        // Polimorfismo: cada subclasse gera seu próprio relatório.
        return relatorio.gerarRelatorio();
    }
}
