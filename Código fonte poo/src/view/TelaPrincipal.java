package view;

import bo.FinanceiroBO;
import bo.RelatorioBO;
import dto.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

public class TelaPrincipal extends JFrame implements ActionListener {
    private FinanceiroBO bo = new FinanceiroBO();
    private RelatorioBO relatorioBO = new RelatorioBO();
    private JTabbedPane abas = new JTabbedPane();
    private JLabel resumo = new JLabel();
    private JTable tabelaCategorias;
    private JTable tabelaInstituicoes;
    private JTable tabelaContas;
    private JTable tabelaDespesas;
    private JTable tabelaRateios;
    private JTable tabelaRelatorios;
    private List<CategoriaCustoDTO> categorias = new ArrayList<>();
    private List<InstituicaoDTO> instituicoes = new ArrayList<>();
    private List<ContaDTO> contas = new ArrayList<>();
    private List<PendenciaDTO> despesas = new ArrayList<>();
    private JComboBox<PendenciaDTO> comboDespesas = new JComboBox<>();
    private JLabel saldo = new JLabel();
    private boolean atualizando = false;
    private String[] tipos = {"Gastos diários", "Gastos mensais", "Gastos anuais",
        "Pagamentos dentro do prazo", "Pagamentos fora do prazo", "Custos por instituição",
        "Custos por conta bancária", "Gastos por categoria", "Rateios por instituição"};
    private JComboBox<String> tipoRelatorio = new JComboBox<>(tipos);
    private JTextField inicio = new JTextField(LocalDate.now().withDayOfYear(1).toString(), 10);
    private JTextField fim = new JTextField(LocalDate.now().toString(), 10);
    private JLabel notaRelatorio = new JLabel("Informe o período e gere um relatório.");
    private String filtroGerado = "";

    public TelaPrincipal() throws Exception {
        super("Sistema de Gerenciamento Financeiro com Rateio");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(resumo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);

        tabelaCategorias = criarTabela("ID", "Descrição");
        tabelaInstituicoes = criarTabela("ID", "Nome", "Cidade", "CNPJ", "Telefone");
        tabelaContas = criarTabela("ID", "Instituição", "Banco", "Agência", "Conta", "Status");
        tabelaDespesas = criarTabela("ID", "Descrição", "Categoria", "Criação", "Vencimento", "Pagamento", "Valor (R$)", "Situação");
        tabelaRateios = criarTabela("ID conta", "Conta bancária", "Valor (R$)");
        tabelaRelatorios = criarTabela("Resultado");

        criarAbaCadastro("Categorias", tabelaCategorias);
        criarAbaCadastro("Instituições", tabelaInstituicoes);
        criarAbaCadastro("Contas bancárias", tabelaContas);
        criarAbaCadastro("Despesas", tabelaDespesas);
        criarAbaRateios();
        criarAbaRelatorios();
        atualizarTudo();
    }

    private JTable criarTabela(String... colunas) {
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        JTable tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        return tabela;
    }

    private DefaultTableModel modelo(JTable tabela) {
        return (DefaultTableModel) tabela.getModel();
    }

    private JButton botao(String texto, String comando) {
        JButton botao = new JButton(texto);
        botao.setActionCommand(comando);
        botao.addActionListener(this);
        return botao;
    }

    private void criarAbaCadastro(String nome, JTable tabela) {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(botao("Novo", "novo"));
        botoes.add(botao("Editar", "editar"));
        botoes.add(botao("Excluir", "excluir"));
        botoes.add(botao("Atualizar", "atualizar"));
        painel.add(botoes, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        abas.addTab(nome, painel);
    }

    private void criarAbaRateios() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(new JLabel("Despesa:"));
        botoes.add(comboDespesas);
        botoes.add(botao("Editar distribuição", "ratear"));
        botoes.add(botao("Atualizar", "atualizar"));
        comboDespesas.setActionCommand("listarRateios");
        comboDespesas.addActionListener(this);
        painel.add(botoes, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaRateios), BorderLayout.CENTER);
        painel.add(saldo, BorderLayout.SOUTH);
        abas.addTab("Rateios", painel);
    }

    private void criarAbaRelatorios() {
        JPanel painel = new JPanel(new BorderLayout());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(tipoRelatorio);
        botoes.add(new JLabel("De (AAAA-MM-DD):"));
        botoes.add(inicio);
        botoes.add(new JLabel("Até:"));
        botoes.add(fim);
        botoes.add(botao("Gerar", "gerar"));
        botoes.add(botao("Exportar CSV", "exportar"));
        painel.add(botoes, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaRelatorios), BorderLayout.CENTER);
        painel.add(notaRelatorio, BorderLayout.SOUTH);
        abas.addTab("Relatórios", painel);
    }

    // Os botões chamam este método. O comando define a operação.
    public void actionPerformed(ActionEvent evento) {
        if (atualizando) {
            return;
        }
        try {
            String comando = evento.getActionCommand();
            switch (comando) {
                case "novo": editarCadastro(false); break;
                case "editar": editarCadastro(true); break;
                case "excluir": excluirCadastro(); break;
                case "atualizar": atualizarTudo(); break;
                case "listarRateios": listarRateios(); break;
                case "ratear": editarRateios(); break;
                case "gerar": gerarRelatorio(); break;
                case "exportar": exportarCSV(); break;
            }
        } catch (Exception e) {
            mostrarErro(e);
        }
    }

    private void mostrarErro(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.ERROR_MESSAGE);
    }

    private String dinheiro(BigDecimal valor) {
        return java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("pt", "BR")).format(valor);
    }

    private void atualizarTudo() throws Exception {
        PendenciaDTO anterior = (PendenciaDTO) comboDespesas.getSelectedItem();
        categorias = bo.categorias();
        instituicoes = bo.instituicoes();
        contas = bo.contas();
        despesas = bo.pendencias();
        modelo(tabelaCategorias).setRowCount(0);
        for (CategoriaCustoDTO c : categorias) {
            modelo(tabelaCategorias).addRow(new Object[]{c.getId(), c.getDescricao()});
        }
        modelo(tabelaInstituicoes).setRowCount(0);
        for (InstituicaoDTO i : instituicoes) {
            modelo(tabelaInstituicoes).addRow(new Object[]{i.getId(), i.getNome(), i.getCidade(), i.getCnpj(), i.getTelefone()});
        }
        modelo(tabelaContas).setRowCount(0);
        for (ContaDTO c : contas) {
            String situacao = "Inativa";
            if (c.isAtiva()) situacao = "Ativa";
            modelo(tabelaContas).addRow(new Object[]{c.getId(), c.getInstituicao().getNome(), c.getBanco(), c.getAgencia(), c.getConta(), situacao});
        }
        modelo(tabelaDespesas).setRowCount(0);
        BigDecimal pagas = BigDecimal.ZERO;
        BigDecimal abertas = BigDecimal.ZERO;
        atualizando = true;
        try {
            comboDespesas.removeAllItems();
            for (PendenciaDTO p : despesas) {
                modelo(tabelaDespesas).addRow(new Object[]{p.getId(), p.getDescricao(), p.getCategoria().getDescricao(), p.getDataCriacao(), p.getDataVencimento(), p.getDataPagamento(), p.getValor(), bo.verificarSituacao(p)});
                comboDespesas.addItem(p);
                if (anterior != null && anterior.getId() == p.getId()) comboDespesas.setSelectedItem(p);
                if (p.getDataPagamento() == null) abertas = abertas.add(p.getValor());
                else pagas = pagas.add(p.getValor());
            }
        } finally {
            atualizando = false;
        }
        resumo.setText("  Despesas: " + despesas.size() + " | Total pago: " + dinheiro(pagas) + " | A pagar: " + dinheiro(abertas));
        listarRateios();
        modelo(tabelaRelatorios).setDataVector(new Object[0][], new String[]{"Resultado"});
        filtroGerado = "";
        notaRelatorio.setText("Informe o período e gere um relatório.");
    }

    private int linhaSelecionada(JTable tabela) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) throw new IllegalArgumentException("Selecione um registro na tabela.");
        return linha;
    }

    private void editarCadastro(boolean editar) throws Exception {
        int aba = abas.getSelectedIndex();
        if (aba == 0) {
            CategoriaCustoDTO categoria = null;
            if (editar) categoria = categorias.get(linhaSelecionada(tabelaCategorias));
            editarCategoria(categoria);
        } else if (aba == 1) {
            InstituicaoDTO instituicao = null;
            if (editar) instituicao = instituicoes.get(linhaSelecionada(tabelaInstituicoes));
            editarInstituicao(instituicao);
        } else if (aba == 2) {
            ContaDTO conta = null;
            if (editar) conta = contas.get(linhaSelecionada(tabelaContas));
            editarConta(conta);
        } else if (aba == 3) {
            PendenciaDTO despesa = null;
            if (editar) despesa = despesas.get(linhaSelecionada(tabelaDespesas));
            editarDespesa(despesa);
        }
    }

    private void excluirCadastro() throws Exception {
        int aba = abas.getSelectedIndex();
        JTable tabela;
        if (aba == 0) tabela = tabelaCategorias;
        else if (aba == 1) tabela = tabelaInstituicoes;
        else if (aba == 2) tabela = tabelaContas;
        else tabela = tabelaDespesas;
        int linha = linhaSelecionada(tabela);
        if (JOptionPane.showConfirmDialog(this, "Excluir o registro selecionado?", "Confirmação", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        if (aba == 0) bo.excluir(categorias.get(linha));
        else if (aba == 1) bo.excluir(instituicoes.get(linha));
        else if (aba == 2) bo.excluir(contas.get(linha));
        else bo.excluir(despesas.get(linha));
        atualizarTudo();
    }

    private JTextField campo(Object valor) {
        JTextField campo = new JTextField(24);
        if (valor != null) campo.setText(valor.toString());
        return campo;
    }

    private boolean formulario(String titulo, String[] nomes, JComponent[] campos) {
        JPanel painel = new JPanel(new GridLayout(nomes.length, 2, 8, 8));
        for (int i = 0; i < nomes.length; i++) {
            painel.add(new JLabel(nomes[i]));
            painel.add(campos[i]);
        }
        return JOptionPane.showConfirmDialog(this, painel, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private String texto(JTextField campo, String nome, int maximo, boolean obrigatorio) {
        String texto = campo.getText().trim();
        if (obrigatorio && texto.isEmpty()) throw new IllegalArgumentException("Informe " + nome + ".");
        if (texto.length() > maximo) throw new IllegalArgumentException(nome + ": máximo de " + maximo + " caracteres.");
        if (texto.isEmpty()) return null;
        return texto;
    }

    private LocalDate data(JTextField campo, boolean opcional) {
        String texto = campo.getText().trim();
        if (opcional && texto.isEmpty()) return null;
        try {
            return LocalDate.parse(texto);
        } catch (Exception e) {
            throw new IllegalArgumentException("Use a data no formato AAAA-MM-DD (ex.: 2026-12-03).");
        }
    }

    private BigDecimal valor(JTextField campo) {
        try {
            BigDecimal valor = new BigDecimal(campo.getText().trim().replace(',', '.')).setScale(2, RoundingMode.UNNECESSARY);
            if (valor.signum() <= 0 || valor.compareTo(new BigDecimal("9999999999.99")) > 0) throw new IllegalArgumentException();
            return valor;
        } catch (Exception e) {
            throw new IllegalArgumentException("Informe um valor positivo com até duas casas decimais.");
        }
    }

    private void editarCategoria(CategoriaCustoDTO c) throws Exception {
        if (c == null) c = new CategoriaCustoDTO(0, null);
        JTextField descricao = campo(c.getDescricao());
        while (formulario("Categoria", new String[]{"Descrição"}, new JComponent[]{descricao})) {
            try {
                String d = texto(descricao, "Descrição", 255, true);
                bo.salvar(new CategoriaCustoDTO(c.getId(), d));
            } catch (Exception e) { mostrarErro(e); continue; }
            atualizarTudo(); return;
        }
    }

    private void editarInstituicao(InstituicaoDTO i) throws Exception {
        if (i == null) i = new InstituicaoDTO(0, null, null, null, null);
        JTextField nome = campo(i.getNome());
        JTextField cidade = campo(i.getCidade());
        JTextField cnpj = campo(i.getCnpj());
        JTextField telefone = campo(i.getTelefone());
        while (formulario("Instituição", new String[]{"Nome", "Cidade", "CNPJ", "Telefone"}, new JComponent[]{nome, cidade, cnpj, telefone})) {
            try {
                InstituicaoDTO nova = new InstituicaoDTO(i.getId(), texto(nome, "Nome", 150, true), texto(cidade, "Cidade", 100, false), texto(cnpj, "CNPJ", 18, false), texto(telefone, "Telefone", 20, false));
                bo.salvar(nova);
            } catch (Exception e) { mostrarErro(e); continue; }
            atualizarTudo(); return;
        }
    }

    private void editarConta(ContaDTO c) throws Exception {
        if (instituicoes.isEmpty()) throw new IllegalArgumentException("Cadastre uma instituição primeiro.");
        if (c == null) c = new ContaDTO(0, null, null, null, null, true);
        JComboBox<InstituicaoDTO> combo = new JComboBox<>();
        for (InstituicaoDTO i : instituicoes) {
            combo.addItem(i);
            if (c.getInstituicao() != null && c.getInstituicao().getId() == i.getId()) combo.setSelectedItem(i);
        }
        JTextField banco = campo(c.getBanco());
        JTextField agencia = campo(c.getAgencia());
        JTextField numero = campo(c.getConta());
        JCheckBox ativa = new JCheckBox("Ativa", c.isAtiva());
        while (formulario("Conta bancária", new String[]{"Instituição", "Banco", "Agência", "Conta", "Status"}, new JComponent[]{combo, banco, agencia, numero, ativa})) {
            try {
                ContaDTO nova = new ContaDTO(c.getId(), (InstituicaoDTO) combo.getSelectedItem(), texto(banco, "Banco", 100, true), texto(agencia, "Agência", 20, true), texto(numero, "Conta", 30, true), ativa.isSelected());
                bo.salvar(nova);
            } catch (Exception e) { mostrarErro(e); continue; }
            atualizarTudo(); return;
        }
    }

    private void editarDespesa(PendenciaDTO p) throws Exception {
        if (categorias.isEmpty()) throw new IllegalArgumentException("Cadastre uma categoria primeiro.");
        if (p == null) p = new PendenciaDTO(0, null, LocalDate.now(), null, LocalDate.now(), null, null);
        JComboBox<CategoriaCustoDTO> combo = new JComboBox<>();
        for (CategoriaCustoDTO c : categorias) {
            combo.addItem(c);
            if (p.getCategoria() != null && p.getCategoria().getId() == c.getId()) combo.setSelectedItem(c);
        }
        JTextField descricao = campo(p.getDescricao());
        JTextField criacao = campo(p.getDataCriacao());
        JTextField vencimento = campo(p.getDataVencimento());
        JTextField pagamento = campo(p.getDataPagamento());
        JTextField quantia = campo(p.getValor());
        pagamento.setEnabled(p.getId() != 0);
        while (formulario("Despesa (datas AAAA-MM-DD)", new String[]{"Categoria", "Descrição", "Criação", "Vencimento", "Data de pagamento (vazio = a pagar)", "Valor (R$)"}, new JComponent[]{combo, descricao, criacao, vencimento, pagamento, quantia})) {
            try {
                LocalDate dataCriacao = data(criacao, false);
                LocalDate dataPagamento = data(pagamento, true);
                PendenciaDTO nova = new PendenciaDTO(p.getId(), (CategoriaCustoDTO) combo.getSelectedItem(), dataCriacao, dataPagamento, data(vencimento, false), texto(descricao, "Descrição", 16000, true), valor(quantia));
                bo.salvar(nova);
            } catch (Exception e) { mostrarErro(e); continue; }
            atualizarTudo(); return;
        }
    }

    private void listarRateios() throws Exception {
        modelo(tabelaRateios).setRowCount(0);
        PendenciaDTO p = (PendenciaDTO) comboDespesas.getSelectedItem();
        if (p == null) {
            saldo.setText("Nenhuma despesa cadastrada.");
            return;
        }
        List<RateioDTO> rateios = bo.rateios(p);
        for (RateioDTO r : rateios) {
            modelo(tabelaRateios).addRow(new Object[]{r.getConta().getId(), r.getConta(), r.getValor()});
        }
        saldo.setText(textoSaldo(p, rateios));
    }

    private String textoSaldo(PendenciaDTO p, List<RateioDTO> rateios) {
        BigDecimal total = bo.totalRateios(rateios);
        return "Total: " + dinheiro(p.getValor()) + " | Rateado: " + dinheiro(total) + " | Restante: " + dinheiro(p.getValor().subtract(total));
    }

    private void editarRateios() throws Exception {
        PendenciaDTO p = (PendenciaDTO) comboDespesas.getSelectedItem();
        if (p == null) throw new IllegalArgumentException("Selecione uma despesa.");
        bo.validarDespesaAberta(p);
        if (contas.isEmpty()) throw new IllegalArgumentException("Cadastre uma conta primeiro.");
        List<RateioDTO> rascunho = bo.rateios(p);
        JComboBox<ContaDTO> combo = new JComboBox<>();
        for (ContaDTO c : contas) {
            if (c.isAtiva()) combo.addItem(c);
        }
        JTextField quantia = new JTextField(10);
        JTable tabela = criarTabela("ID conta", "Conta", "Valor (R$)");
        JLabel total = new JLabel();
        JPanel painel = new JPanel(new BorderLayout());
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        campos.add(combo);
        campos.add(new JLabel("Valor (R$):"));
        campos.add(quantia);
        painel.add(campos, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        painel.add(total, BorderLayout.SOUTH);
        String[] opcoes = {"Adicionar / substituir", "Remover selecionado", "Salvar distribuição", "Cancelar"};
        // O rascunho só é gravado no banco quando o usuário escolhe Salvar.
        while (true) {
            modelo(tabela).setRowCount(0);
            for (RateioDTO r : rascunho) modelo(tabela).addRow(new Object[]{r.getConta().getId(), r.getConta(), r.getValor()});
            total.setText(textoSaldo(p, rascunho));
            int opcao = JOptionPane.showOptionDialog(this, painel, "Distribuição - " + p.getDescricao(), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (opcao == 3 || opcao == -1) return;
            try {
                if (opcao == 0) {
                    ContaDTO c = (ContaDTO) combo.getSelectedItem();
                    if (c == null) throw new IllegalArgumentException("Selecione uma conta ativa.");
                    BigDecimal v = valor(quantia);
                    bo.adicionarRateio(p, rascunho, c, v);
                    quantia.setText("");
                } else if (opcao == 1) {
                    rascunho.remove(linhaSelecionada(tabela));
                } else if (opcao == 2) {
                    bo.salvarRateios(p, rascunho);
                }
            } catch (Exception e) { mostrarErro(e); continue; }
            if (opcao == 2) { atualizarTudo(); return; }
        }
    }

    private String filtroAtual() {
        return tipoRelatorio.getSelectedIndex() + "|" + inicio.getText() + "|" + fim.getText();
    }

    private void gerarRelatorio() throws Exception {
        LocalDate a = data(inicio, false);
        LocalDate b = data(fim, false);
        ResultadoRelatorioDTO resultado = relatorioBO.gerarRelatorio(tipoRelatorio.getSelectedIndex(), a, b);
        DefaultTableModel m = modelo(tabelaRelatorios);
        m.setDataVector(new Object[0][], resultado.getColunas());
        for (Object[] linha : resultado.getLinhas()) m.addRow(linha);
        filtroGerado = filtroAtual();
        String criterio = "Data de pagamento (somente despesas pagas).";
        if (tipoRelatorio.getSelectedIndex() == 8) criterio = "Data de criação (rateios pagos e em aberto).";
        notaRelatorio.setText(resultado.getLinhas().size() + " registro(s) | " + criterio);
    }

    private String csv(Object valor) {
        String s = "";
        if (valor != null) s = valor.toString();
        if (valor instanceof BigDecimal) s = ((BigDecimal) valor).toPlainString().replace('.', ',');
        if (valor instanceof String && s.matches("^[\\s]*[=+@-].*")) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private void exportarCSV() throws Exception {
        DefaultTableModel m = modelo(tabelaRelatorios);
        if (m.getRowCount() == 0 || !filtroAtual().equals(filtroGerado)) throw new IllegalArgumentException("Gere um relatório com os filtros atuais primeiro.");
        JFileChooser seletor = new JFileChooser();
        seletor.setSelectedFile(new File("relatorio.csv"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File arquivo = seletor.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".csv")) arquivo = new File(arquivo.getPath() + ".csv");
        if (arquivo.exists() && JOptionPane.showConfirmDialog(this, "Substituir arquivo?", "Confirmação", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo.toPath(), StandardCharsets.UTF_8)) {
            escritor.write('\ufeff');
            for (int c = 0; c < m.getColumnCount(); c++) {
                if (c > 0) escritor.write(';');
                escritor.write(csv(m.getColumnName(c)));
            }
            escritor.newLine();
            for (int i = 0; i < m.getRowCount(); i++) {
                for (int c = 0; c < m.getColumnCount(); c++) {
                    if (c > 0) escritor.write(';');
                    escritor.write(csv(m.getValueAt(i, c)));
                }
                escritor.newLine();
            }
        }
        JOptionPane.showMessageDialog(this, "Relatório exportado com sucesso.");
    }
}
