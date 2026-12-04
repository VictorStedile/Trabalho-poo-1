package bo;

import dao.FinanceiroDAO;
import dto.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// BO: valida os dados e coordena as operações do sistema.
public class FinanceiroBO {
    private FinanceiroDAO dao = new FinanceiroDAO();

    public List<CategoriaCustoDTO> categorias() throws SQLException { return dao.categorias(); }
    public List<InstituicaoDTO> instituicoes() throws SQLException { return dao.instituicoes(); }
    public List<ContaDTO> contas() throws SQLException { return dao.contas(); }
    public List<PendenciaDTO> pendencias() throws SQLException { return dao.pendencias(); }
    public List<RateioDTO> rateios(PendenciaDTO p) throws SQLException { return dao.rateios(p); }

    private void validarTexto(String texto, String nome, int maximo, boolean obrigatorio) {
        if (obrigatorio && (texto == null || texto.trim().isEmpty())) {
            throw new IllegalArgumentException("Informe " + nome + ".");
        }
        if (texto != null && texto.length() > maximo) {
            throw new IllegalArgumentException(nome + ": máximo de " + maximo + " caracteres.");
        }
    }

    public void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0 || valor.stripTrailingZeros().scale() > 2
                || valor.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new IllegalArgumentException("Informe um valor positivo com até duas casas decimais, dentro do limite permitido.");
        }
    }

    public void salvar(CategoriaCustoDTO x) throws SQLException {
        validarTexto(x.getDescricao(), "Descrição", 255, true);
        if (x.getDescricao().getBytes(StandardCharsets.UTF_8).length > 255) {
            throw new IllegalArgumentException("Descrição ultrapassa 255 bytes.");
        }
        dao.salvar(x);
    }

    public void salvar(InstituicaoDTO x) throws SQLException {
        validarTexto(x.getNome(), "Nome", 150, true);
        validarTexto(x.getCidade(), "Cidade", 100, false);
        validarTexto(x.getCnpj(), "CNPJ", 18, false);
        validarTexto(x.getTelefone(), "Telefone", 20, false);
        dao.salvar(x);
    }

    public void salvar(ContaDTO x) throws SQLException {
        if (x.getInstituicao() == null || x.getInstituicao().getId() <= 0) {
            throw new IllegalArgumentException("Selecione uma instituição.");
        }
        validarTexto(x.getBanco(), "Banco", 100, true);
        validarTexto(x.getAgencia(), "Agência", 20, true);
        validarTexto(x.getConta(), "Conta", 30, true);
        if (x.getId() == 0) {
            dao.inserirConta(x);
            return;
        }
        // A mesma conexão mantém as consultas e a gravação na mesma transação.
        try (Connection c = dao.abrirConexao()) {
            c.setAutoCommit(false);
            try {
                int instituicao = dao.instituicaoDaConta(c, x.getId());
                if (instituicao != x.getInstituicao().getId() && dao.contaTemRateios(c, x.getId())) {
                    throw new IllegalArgumentException("Uma conta com rateios não pode mudar de instituição.");
                }
                dao.atualizarConta(c, x);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void validarPendencia(PendenciaDTO x) {
        if (x.getCategoria() == null || x.getCategoria().getId() <= 0) {
            throw new IllegalArgumentException("Selecione uma categoria.");
        }
        validarTexto(x.getDescricao(), "Descrição", 16000, true);
        validarValor(x.getValor());
        if (x.getDataCriacao() == null || x.getDataVencimento() == null) {
            throw new IllegalArgumentException("Informe as datas de criação e vencimento.");
        }
        LocalDate pagamento = x.getDataPagamento();
        if (pagamento != null) {
            if (pagamento.isBefore(x.getDataCriacao())) throw new IllegalArgumentException("Pagamento não pode anteceder a criação.");
            if (pagamento.isAfter(LocalDate.now())) throw new IllegalArgumentException("Pagamento não pode estar no futuro.");
            if (x.getId() == 0) throw new IllegalArgumentException("Cadastre a despesa, distribua o rateio e só então registre o pagamento.");
        }
    }

    public void validarPagamento(PendenciaDTO x, BigDecimal total) {
        if (total.compareTo(x.getValor()) > 0) {
            throw new IllegalArgumentException("O novo valor é menor que o total já rateado.");
        }
        if (x.getDataPagamento() != null && total.compareTo(x.getValor()) != 0) {
            throw new IllegalArgumentException("Para registrar o pagamento, o valor deve estar totalmente rateado.");
        }
    }

    public void salvar(PendenciaDTO x) throws SQLException {
        validarPendencia(x);
        if (x.getId() == 0) {
            dao.inserirPendencia(x);
            return;
        }
        try (Connection c = dao.abrirConexao()) {
            c.setAutoCommit(false);
            try {
                dao.bloquearPendencia(c, x.getId());
                validarPagamento(x, dao.somaRateios(c, x.getId()));
                dao.atualizarPendencia(c, x);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public String verificarSituacao(PendenciaDTO p) {
        if (p.getDataPagamento() != null) {
            if (p.getDataPagamento().isAfter(p.getDataVencimento())) return "Paga fora do prazo";
            return "Paga no prazo";
        }
        if (LocalDate.now().isAfter(p.getDataVencimento())) return "Vencida";
        return "A pagar";
    }

    public BigDecimal totalRateios(List<RateioDTO> rateios) {
        BigDecimal total = BigDecimal.ZERO;
        for (RateioDTO r : rateios) total = total.add(r.getValor());
        return total;
    }

    public void validarDespesaAberta(PendenciaDTO p) {
        if (p == null || p.getId() <= 0) throw new IllegalArgumentException("Selecione uma despesa cadastrada.");
        if (p.getDataPagamento() != null) throw new IllegalArgumentException("Reabra a despesa (limpe a data de pagamento) antes de alterar os rateios ou excluir.");
    }

    // Altera apenas o rascunho da tela, sem gravar no banco.
    public void adicionarRateio(PendenciaDTO p, List<RateioDTO> rateios, ContaDTO conta, BigDecimal valor) {
        validarDespesaAberta(p);
        validarValor(valor);
        if (conta == null || conta.getId() <= 0 || !conta.isAtiva()) throw new IllegalArgumentException("Selecione uma conta ativa.");
        BigDecimal total = totalRateios(rateios).add(valor);
        int existente = -1;
        for (int i = 0; i < rateios.size(); i++) {
            if (rateios.get(i).getConta().getId() == conta.getId()) {
                existente = i;
                total = total.subtract(rateios.get(i).getValor());
                break;
            }
        }
        if (total.compareTo(p.getValor()) > 0) throw new IllegalArgumentException("O total excede o valor da despesa.");
        RateioDTO novo = new RateioDTO(0, p, conta, valor);
        if (existente >= 0) rateios.set(existente, novo);
        else rateios.add(novo);
    }

    public void validarDistribuicao(PendenciaDTO p, List<RateioDTO> novos) {
        validarDespesaAberta(p);
        List<Integer> ids = new ArrayList<>();
        for (RateioDTO r : novos) {
            validarValor(r.getValor());
            if (r.getConta() == null || r.getConta().getId() <= 0) throw new IllegalArgumentException("Selecione uma conta.");
            int id = r.getConta().getId();
            if (ids.contains(id)) throw new IllegalArgumentException("Não repita a mesma conta.");
            ids.add(id);
        }
        if (totalRateios(novos).compareTo(p.getValor()) > 0) throw new IllegalArgumentException("A soma dos rateios não pode exceder o valor da despesa.");
    }

    public void salvarRateios(PendenciaDTO p, List<RateioDTO> novos) throws SQLException {
        try (Connection c = dao.abrirConexao()) {
            c.setAutoCommit(false);
            try {
                PendenciaDTO atual = dao.bloquearPendencia(c, p.getId());
                validarDistribuicao(atual, novos);
                for (RateioDTO r : novos) {
                    int id = r.getConta().getId();
                    if (!dao.contaAtiva(c, id)) {
                        BigDecimal anterior = dao.valorRateioAnterior(c, p.getId(), id);
                        if (anterior == null || anterior.compareTo(r.getValor()) != 0) {
                            throw new IllegalArgumentException("Não é possível criar ou alterar rateio de conta inativa.");
                        }
                    }
                }
                dao.apagarRateios(c, p.getId());
                for (RateioDTO r : novos) dao.inserirRateio(c, p.getId(), r);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void excluir(CategoriaCustoDTO x) throws SQLException { dao.excluir(x); }
    public void excluir(InstituicaoDTO x) throws SQLException { dao.excluir(x); }
    public void excluir(ContaDTO x) throws SQLException { dao.excluir(x); }
    public void excluir(PendenciaDTO x) throws SQLException {
        try (Connection c = dao.abrirConexao()) {
            c.setAutoCommit(false);
            try {
                validarDespesaAberta(dao.bloquearPendencia(c, x.getId()));
                dao.apagarRateios(c, x.getId());
                dao.excluirPendencia(c, x.getId());
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
