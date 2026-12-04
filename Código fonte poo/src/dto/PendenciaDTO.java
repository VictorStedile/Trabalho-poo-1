package dto;
import java.math.BigDecimal;
import java.time.LocalDate;
public class PendenciaDTO {
    private int id;
    private CategoriaCustoDTO categoria;
    private LocalDate dataCriacao, dataPagamento, dataVencimento;
    private String descricao;
    private BigDecimal valor;
    public PendenciaDTO(int id, CategoriaCustoDTO categoria, LocalDate dataCriacao, LocalDate dataPagamento, LocalDate dataVencimento, String descricao, BigDecimal valor) {
        this.id = id;
        this.categoria = categoria;
        this.dataCriacao = dataCriacao;
        this.dataPagamento = dataPagamento;
        this.dataVencimento = dataVencimento;
        this.descricao = descricao;
        this.valor = valor;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public CategoriaCustoDTO getCategoria() {
        return categoria;
    }
    public void setCategoria(CategoriaCustoDTO categoria) {
        this.categoria = categoria;
    }
    public LocalDate getDataCriacao() {
        return dataCriacao;
    }
    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
    public LocalDate getDataPagamento() {
        return dataPagamento;
    }
    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }
    public LocalDate getDataVencimento() {
        return dataVencimento;
    }
    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }
    public String getDescricao() {
        return descricao;
    }
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public BigDecimal getValor() {
        return valor;
    }
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
    @Override public String toString() {
        return "#" + id + " - " + descricao;
    }
}
