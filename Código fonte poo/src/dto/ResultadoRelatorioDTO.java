package dto;

import java.util.List;

// Classe comum que armazena o resultado de qualquer relatório.
public class ResultadoRelatorioDTO {
    private String[] colunas;
    private List<Object[]> linhas;

    public ResultadoRelatorioDTO(String[] colunas, List<Object[]> linhas) {
        this.colunas = colunas;
        this.linhas = linhas;
    }

    public String[] getColunas() {
        return colunas;
    }

    public void setColunas(String[] colunas) {
        this.colunas = colunas;
    }

    public List<Object[]> getLinhas() {
        return linhas;
    }

    public void setLinhas(List<Object[]> linhas) {
        this.linhas = linhas;
    }
}
