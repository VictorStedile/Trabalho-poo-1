package dao;
import database.Conexao;
import dto.ResultadoRelatorioDTO;
import java.time.LocalDate;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {
    private ResultadoRelatorioDTO consultar(LocalDate dataInicio, LocalDate dataFim, String[] colunas, String sql) throws SQLException {
        List<Object[]> linhas = new ArrayList<>();
        try (Connection c = Conexao.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataInicio));
            ps.setDate(2, Date.valueOf(dataFim));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] linha = new Object[colunas.length];
                    for (int i = 0; i < colunas.length; i++) {
                        linha[i] = rs.getObject(i + 1);
                    }
                    linhas.add(linha);
                }
            }
        }
        return new ResultadoRelatorioDTO(colunas, linhas);
    }

    public ResultadoRelatorioDTO gastos(LocalDate inicio, LocalDate fim, String periodo) throws SQLException {
        String grupo;
        if ("diario".equals(periodo)) {
            grupo = "%Y-%m-%d";
        } else if ("mensal".equals(periodo)) {
            grupo = "%Y-%m";
        } else {
            grupo = "%Y";
        }
        return consultar(inicio, fim, new String[]{"Período","Qtd. despesas","Total pago (R$)"},"SELECT DATE_FORMAT(data_pagamento,'"+grupo+"') AS periodo,COUNT(*),SUM(valor) FROM pendencia WHERE data_pagamento BETWEEN ? AND ? GROUP BY periodo ORDER BY periodo");
    }

    public ResultadoRelatorioDTO pagamentos(LocalDate inicio, LocalDate fim, boolean noPrazo) throws SQLException {
        return consultar(inicio, fim, new String[]{"ID","Despesa","Vencimento","Pagamento","Valor (R$)"},"SELECT id,descricao,data_vencimento,data_pagamento,valor FROM pendencia WHERE data_pagamento BETWEEN ? AND ? AND data_pagamento "+(noPrazo?"<=":">")+" data_vencimento ORDER BY data_pagamento,id");
    }

    public ResultadoRelatorioDTO custos(LocalDate inicio, LocalDate fim, boolean porConta) throws SQLException {
        String base=" FROM rateio r JOIN contas c ON c.id=r.id_conta JOIN instituicao i ON i.id=c.id_instituicao JOIN pendencia p ON p.id=r.id_pendencia WHERE p.data_pagamento BETWEEN ? AND ? ";
        if (porConta) return consultar(inicio, fim, new String[]{"ID conta","Instituição","Banco","Conta","Total pago (R$)"},"SELECT c.id,i.nome,c.banco,c.conta,SUM(r.valor)"+base+"GROUP BY c.id,i.nome,c.banco,c.conta ORDER BY i.nome,c.id");
        return consultar(inicio, fim, new String[]{"ID","Instituição","Total pago (R$)"},"SELECT i.id,i.nome,SUM(r.valor)"+base+"GROUP BY i.id,i.nome ORDER BY i.nome,i.id");
    }

    public ResultadoRelatorioDTO categorias(LocalDate inicio, LocalDate fim) throws SQLException {
        return consultar(inicio, fim, new String[]{"ID","Categoria","Total pago (R$)"},"SELECT c.id,c.descricao,SUM(p.valor) FROM categoria_custo c JOIN pendencia p ON p.id_categoria=c.id WHERE p.data_pagamento BETWEEN ? AND ? GROUP BY c.id,c.descricao ORDER BY c.descricao");
    }

    public ResultadoRelatorioDTO rateios(LocalDate inicio, LocalDate fim) throws SQLException {
        return consultar(inicio, fim, new String[]{"ID","Instituição","Rateado (R$)","Pago (R$)","A pagar (R$)"},"SELECT i.id,i.nome,SUM(r.valor),SUM(CASE WHEN p.data_pagamento IS NOT NULL THEN r.valor ELSE 0 END),SUM(CASE WHEN p.data_pagamento IS NULL THEN r.valor ELSE 0 END) FROM rateio r JOIN contas c ON c.id=r.id_conta JOIN instituicao i ON i.id=c.id_instituicao JOIN pendencia p ON p.id=r.id_pendencia WHERE p.data_criacao BETWEEN ? AND ? GROUP BY i.id,i.nome ORDER BY i.nome,i.id");
    }
}
