package br.com.finanplane.model;

/** Tipo de movimentação: entrada (receita) ou saída (despesa). */
public enum TipoLancamento {
    RECEITA("Receita"),
    DESPESA("Despesa");

    private final String descricao;

    TipoLancamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
