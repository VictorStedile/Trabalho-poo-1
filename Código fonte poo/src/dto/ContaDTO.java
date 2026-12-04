package dto;
public class ContaDTO {
    private int id;
    private InstituicaoDTO instituicao;
    private String banco, agencia, conta;
    private boolean status;
    public ContaDTO(int id, InstituicaoDTO instituicao, String banco, String agencia, String conta, boolean status) {
        this.id = id;
        this.instituicao = instituicao;
        this.banco = banco;
        this.agencia = agencia;
        this.conta = conta;
        this.status = status;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public InstituicaoDTO getInstituicao() {
        return instituicao;
    }
    public void setInstituicao(InstituicaoDTO instituicao) {
        this.instituicao = instituicao;
    }
    public String getBanco() {
        return banco;
    }
    public void setBanco(String banco) {
        this.banco = banco;
    }
    public String getAgencia() {
        return agencia;
    }
    public void setAgencia(String agencia) {
        this.agencia = agencia;
    }
    public String getConta() {
        return conta;
    }
    public void setConta(String conta) {
        this.conta = conta;
    }
    public boolean isAtiva() {
        return status;
    }
    public boolean getStatus() {
        return status;
    }
    public void setStatus(boolean status) {
        this.status = status;
    }
    @Override public String toString() {
        return instituicao + " | " + banco + " - " + conta + (status ? "" : " (inativa)");
    }
}
