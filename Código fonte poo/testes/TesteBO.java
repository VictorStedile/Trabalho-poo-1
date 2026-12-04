import bo.*;
import dto.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Testes de regras de negócio sem precisar conectar ao banco.
public class TesteBO {
    private static int total = 0;
    private static void verificar(boolean condicao) {
        if (!condicao) throw new AssertionError("Teste falhou: " + (total + 1));
        total++;
    }
    public static void main(String[] args) throws Exception {
        FinanceiroBO bo = new FinanceiroBO();
        LocalDate hoje = LocalDate.now();
        CategoriaCustoDTO categoria = new CategoriaCustoDTO(1, "Energia");
        InstituicaoDTO instituicao = new InstituicaoDTO(1, "Instituição", null, null, null);
        ContaDTO conta = new ContaDTO(1, instituicao, "Banco", "001", "001-0", true);
        ContaDTO segunda = new ContaDTO(2, instituicao, "Banco", "001", "002-0", true);
        PendenciaDTO p = new PendenciaDTO(1, categoria, hoje.minusDays(2), null, hoje.plusDays(1), "Teste", new BigDecimal("100.00"));
        bo.validarPendencia(p);
        verificar(bo.verificarSituacao(p).equals("A pagar"));
        p.setDataVencimento(hoje.minusDays(1));
        verificar(bo.verificarSituacao(p).equals("Vencida"));
        List<RateioDTO> lista = new ArrayList<>();
        bo.adicionarRateio(p, lista, conta, new BigDecimal("60"));
        bo.adicionarRateio(p, lista, segunda, new BigDecimal("40"));
        verificar(bo.totalRateios(lista).compareTo(p.getValor()) == 0);
        bo.validarDistribuicao(p, lista);
        bo.adicionarRateio(p, lista, segunda, new BigDecimal("30"));
        verificar(lista.size() == 2 && bo.totalRateios(lista).compareTo(new BigDecimal("90")) == 0);
        try { bo.adicionarRateio(p, lista, segunda, new BigDecimal("41")); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        conta.setStatus(false);
        try { bo.adicionarRateio(p, lista, conta, new BigDecimal("10")); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        p.setDataPagamento(hoje);
        verificar(bo.verificarSituacao(p).equals("Paga fora do prazo"));
        try { bo.validarPagamento(p, bo.totalRateios(lista)); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        bo.validarPagamento(p, new BigDecimal("100")); verificar(true);
        try { bo.validarDespesaAberta(p); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        p.setDataPagamento(hoje.minusDays(1)); verificar(bo.verificarSituacao(p).equals("Paga no prazo"));
        try { bo.validarValor(new BigDecimal("0")); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        try { bo.validarValor(new BigDecimal("1.001")); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        try { new RelatorioBO().gerarRelatorio(0, hoje, hoje.minusDays(1)); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        p.setDataPagamento(null); lista.add(lista.get(0));
        try { bo.validarDistribuicao(p, lista); throw new AssertionError(); }
        catch (IllegalArgumentException e) { verificar(true); }
        System.out.println(total + " testes aprovados.");
    }
}
