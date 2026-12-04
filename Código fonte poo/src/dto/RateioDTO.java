package dto;
import java.math.BigDecimal;
public class RateioDTO {
    private int id;
    private PendenciaDTO pendencia;
    private ContaDTO conta;
    private BigDecimal valor;
    public RateioDTO(int id, PendenciaDTO pendencia, ContaDTO conta, BigDecimal valor) {
        this.id = id;
        this.pendencia = pendencia;
        this.conta = conta;
        this.valor = valor;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public PendenciaDTO getPendencia() {
        return pendencia;
    }
    public void setPendencia(PendenciaDTO pendencia) {
        this.pendencia = pendencia;
    }
    public ContaDTO getConta() {
        return conta;
    }
    public void setConta(ContaDTO conta) {
        this.conta = conta;
    }
    public BigDecimal getValor() {
        return valor;
    }
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
}
