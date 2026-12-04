package dto;
public class InstituicaoDTO {
    private int id;
    private String nome, cidade, cnpj, telefone;
    public InstituicaoDTO(int id, String nome, String cidade, String cnpj, String telefone) {
        this.id = id;
        this.nome = nome;
        this.cidade = cidade;
        this.cnpj = cnpj;
        this.telefone = telefone;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public String getCidade() {
        return cidade;
    }
    public void setCidade(String cidade) {
        this.cidade = cidade;
    }
    public String getCnpj() {
        return cnpj;
    }
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }
    public String getTelefone() {
        return telefone;
    }
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
    @Override public String toString() {
        return nome;
    }
}
