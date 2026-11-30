package br.com.finanplane.util;

import br.com.finanplane.model.Usuario;

/** Guarda o usuário logado durante a execução do sistema. */
public final class Sessao {

    private static Usuario usuarioLogado;

    private Sessao() {
    }

    public static Usuario getUsuario() {
        return usuarioLogado;
    }

    public static int getIdUsuario() {
        return usuarioLogado.getId();
    }

    public static void iniciar(Usuario u) {
        usuarioLogado = u;
    }

    public static void encerrar() {
        usuarioLogado = null;
    }
}
