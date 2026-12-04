package dao;
import database.Conexao;
import dto.*;
import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class FinanceiroDAO {
    // Preenche os parâmetros das consultas SQL.
    private static void parametros(PreparedStatement ps, Object... valores) throws SQLException {
        for (int i = 0; i < valores.length; i++) {
            ps.setObject(i + 1, valores[i]);
        }
    }
    private static void executar(Connection c, String sql, Object... valores) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement(sql)) {
            parametros(ps,valores);
            ps.executeUpdate();
        }
    }
    private static void executar(String sql, Object... valores) throws SQLException {
        try (Connection c=Conexao.conectar()) {
            executar(c,sql,valores);
        }
    }
    private static LocalDate data(ResultSet rs,String coluna) throws SQLException {
        java.sql.Date d = rs.getDate(coluna);
        if (d == null) return null;
        return d.toLocalDate();
    }
    public List<CategoriaCustoDTO> categorias() throws SQLException {
        List<CategoriaCustoDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM categoria_custo ORDER BY id";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql); ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                lista.add(new CategoriaCustoDTO(r.getInt("id"), r.getString("descricao")));
            }
        }
        return lista;
    }
    public List<InstituicaoDTO> instituicoes() throws SQLException {
        List<InstituicaoDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM instituicao ORDER BY id";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql); ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                lista.add(new InstituicaoDTO(r.getInt("id"), r.getString("nome"), r.getString("cidade"), r.getString("cnpj"), r.getString("telefone")));
            }
        }
        return lista;
    }
    public List<ContaDTO> contas() throws SQLException {
        List<ContaDTO> lista = new ArrayList<>();
        String sql = "SELECT c.*, i.nome, i.cidade, i.cnpj, i.telefone FROM contas c JOIN instituicao i ON i.id=c.id_instituicao ORDER BY c.id";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql); ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                InstituicaoDTO instituicao = new InstituicaoDTO(r.getInt("id_instituicao"), r.getString("nome"), r.getString("cidade"), r.getString("cnpj"), r.getString("telefone"));
                lista.add(new ContaDTO(r.getInt("id"), instituicao, r.getString("banco"), r.getString("agencia"), r.getString("conta"), r.getBoolean("status")));
            }
        }
        return lista;
    }
    public List<PendenciaDTO> pendencias() throws SQLException {
        List<PendenciaDTO> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.descricao AS categoria FROM pendencia p JOIN categoria_custo c ON c.id=p.id_categoria ORDER BY p.id";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql); ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                CategoriaCustoDTO categoria = new CategoriaCustoDTO(r.getInt("id_categoria"), r.getString("categoria"));
                lista.add(new PendenciaDTO(r.getInt("id"), categoria, data(r,"data_criacao"), data(r,"data_pagamento"), data(r,"data_vencimento"), r.getString("descricao"), r.getBigDecimal("valor")));
            }
        }
        return lista;
    }
    public List<RateioDTO> rateios(PendenciaDTO p) throws SQLException {
        List<RateioDTO> lista = new ArrayList<>();
        List<ContaDTO> contas = contas();
        String sql = "SELECT * FROM rateio WHERE id_pendencia=? ORDER BY id";
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    for (ContaDTO conta : contas) {
                        if (conta.getId() == r.getInt("id_conta")) {
                            lista.add(new RateioDTO(r.getInt("id"), p, conta, r.getBigDecimal("valor")));
                            break;
                        }
                    }
                }
            }
        }
        return lista;
    }
    public void salvar(CategoriaCustoDTO x) throws SQLException {
        if (x.getId()==0) executar("INSERT INTO categoria_custo(descricao) VALUES (?)",x.getDescricao()); else executar("UPDATE categoria_custo SET descricao=? WHERE id=?",x.getDescricao(),x.getId());
    }
    public void salvar(InstituicaoDTO x) throws SQLException {
        if (x.getId()==0) executar("INSERT INTO instituicao(nome,cidade,cnpj,telefone) VALUES (?,?,?,?)",x.getNome(),x.getCidade(),x.getCnpj(),x.getTelefone()); else executar("UPDATE instituicao SET nome=?,cidade=?,cnpj=?,telefone=? WHERE id=?",x.getNome(),x.getCidade(),x.getCnpj(),x.getTelefone(),x.getId());
    }
    // As operacoes abaixo usam a mesma conexao da transacao aberta pelo BO.
    public Connection abrirConexao() throws SQLException {
        return Conexao.conectar();
    }
    public void inserirConta(ContaDTO x) throws SQLException {
        executar("INSERT INTO contas(id_instituicao,banco,agencia,conta,status) VALUES (?,?,?,?,?)",
            x.getInstituicao().getId(), x.getBanco(), x.getAgencia(), x.getConta(), x.isAtiva());
    }
    public int instituicaoDaConta(Connection c, int id) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("SELECT id_instituicao FROM contas WHERE id=? FOR UPDATE")) {
            ps.setInt(1,id);
            try (ResultSet r=ps.executeQuery()) {
                if (!r.next()) throw new SQLException("Conta não encontrada.");
                return r.getInt(1);
            }
        }
    }
    public boolean contaTemRateios(Connection c,int id) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("SELECT id FROM rateio WHERE id_conta=? LIMIT 1")) {
            ps.setInt(1,id);
            try (ResultSet r=ps.executeQuery()) { return r.next(); }
        }
    }
    public void atualizarConta(Connection c,ContaDTO x) throws SQLException {
        executar(c,"UPDATE contas SET id_instituicao=?,banco=?,agencia=?,conta=?,status=? WHERE id=?",x.getInstituicao().getId(),x.getBanco(),x.getAgencia(),x.getConta(),x.isAtiva(),x.getId());
    }
    public BigDecimal somaRateios(Connection c,int id) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("SELECT COALESCE(SUM(valor),0) FROM rateio WHERE id_pendencia=?")) {
            ps.setInt(1,id);
            try (ResultSet r=ps.executeQuery()) { r.next(); return r.getBigDecimal(1); }
        }
    }
    public PendenciaDTO bloquearPendencia(Connection c,int id) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("SELECT valor,data_pagamento FROM pendencia WHERE id=? FOR UPDATE")) {
            ps.setInt(1,id);
            try (ResultSet r=ps.executeQuery()) {
                if (!r.next()) throw new SQLException("Despesa não encontrada.");
                return new PendenciaDTO(id,null,null,data(r,"data_pagamento"),null,null,r.getBigDecimal("valor"));
            }
        }
    }
    public void inserirPendencia(PendenciaDTO x) throws SQLException {
        executar("INSERT INTO pendencia(id_categoria,data_criacao,data_pagamento,data_vencimento,descricao,valor) VALUES (?,?,?,?,?,?)",x.getCategoria().getId(),x.getDataCriacao(),x.getDataPagamento(),x.getDataVencimento(),x.getDescricao(),x.getValor());
    }
    public void atualizarPendencia(Connection c,PendenciaDTO x) throws SQLException {
        executar(c,"UPDATE pendencia SET id_categoria=?,data_criacao=?,data_pagamento=?,data_vencimento=?,descricao=?,valor=? WHERE id=?",x.getCategoria().getId(),x.getDataCriacao(),x.getDataPagamento(),x.getDataVencimento(),x.getDescricao(),x.getValor(),x.getId());
    }
    public BigDecimal valorRateioAnterior(Connection c,int idDespesa,int idConta) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("SELECT SUM(valor) FROM rateio WHERE id_pendencia=? AND id_conta=?")) {
            ps.setInt(1,idDespesa);
            ps.setInt(2,idConta);
            try (ResultSet rs=ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }
    public boolean contaAtiva(Connection c,int id) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("SELECT status FROM contas WHERE id=? FOR UPDATE")) {
            ps.setInt(1,id);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Conta não encontrada.");
                return rs.getBoolean(1);
            }
        }
    }
    public void apagarRateios(Connection c,int id) throws SQLException {
        executar(c,"DELETE FROM rateio WHERE id_pendencia=?",id);
    }
    public void inserirRateio(Connection c,int id,RateioDTO r) throws SQLException {
        executar(c,"INSERT INTO rateio(id_pendencia,id_conta,valor) VALUES (?,?,?)",id,r.getConta().getId(),r.getValor());
    }
    public void excluir(CategoriaCustoDTO x) throws SQLException {
        executar("DELETE FROM categoria_custo WHERE id=?",x.getId());
    }
    public void excluir(InstituicaoDTO x) throws SQLException {
        executar("DELETE FROM instituicao WHERE id=?",x.getId());
    }
    public void excluir(ContaDTO x) throws SQLException {
        executar("DELETE FROM contas WHERE id=?",x.getId());
    }
    public void excluirPendencia(Connection c,int id) throws SQLException {
        executar(c,"DELETE FROM pendencia WHERE id=?",id);
    }
}
