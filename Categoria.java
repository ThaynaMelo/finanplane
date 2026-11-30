package br.com.finanplane.model;

import java.util.Objects;

public class Categoria {

    private int id;
    private int idUsuario;
    private String nome;
    private TipoLancamento tipo;
    private String descricao;

    public Categoria() {
    }

    public Categoria(int idUsuario, String nome, TipoLancamento tipo, String descricao) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.tipo = tipo;
        this.descricao = descricao;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public TipoLancamento getTipo() { return tipo; }
    public void setTipo(TipoLancamento tipo) { this.tipo = tipo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    /** Usado nos JComboBox. */
    @Override
    public String toString() {
        return nome;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria)) return false;
        return id == ((Categoria) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
