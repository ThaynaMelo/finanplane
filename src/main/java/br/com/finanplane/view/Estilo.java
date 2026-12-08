package br.com.finanplane.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/** Cores e componentes padronizados (identidade visual do FinanPlane). */
public final class Estilo {

    public static final Color PRIMARIA = new Color(0x1E, 0x3A, 0x8A);   // azul escuro
    public static final Color SECUNDARIA = new Color(0x25, 0x63, 0xEB); // azul
    public static final Color FUNDO = new Color(0xF3, 0xF4, 0xF6);
    public static final Color BRANCO = Color.WHITE;
    public static final Color TEXTO = new Color(0x11, 0x18, 0x27);
    public static final Color VERDE = new Color(0x05, 0x96, 0x69);
    public static final Color VERMELHO = new Color(0xDC, 0x26, 0x26);
    public static final Color AMARELO = new Color(0xD9, 0x77, 0x06);
    public static final Color CINZA = new Color(0x6B, 0x72, 0x80);

    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font VALOR = new Font("Segoe UI", Font.BOLD, 18);

    private Estilo() {
    }

    public static JButton botao(String texto, Color cor) {
        JButton b = new JButton(texto);
        b.setBackground(cor);
        b.setForeground(BRANCO);
        b.setFont(NORMAL.deriveFont(Font.BOLD));
        b.setFocusPainted(true);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(Math.max(110, texto.length() * 9 + 30), 34));
        return b;
    }

    public static JButton botao(String texto) {
        return botao(texto, SECUNDARIA);
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(TITULO);
        l.setForeground(PRIMARIA);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return l;
    }

    public static void configurarTabela(JTable t) {
        t.setRowHeight(26);
        t.setFont(NORMAL);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        JTableHeader h = t.getTableHeader();
        h.setFont(NORMAL.deriveFont(Font.BOLD));
        h.setBackground(PRIMARIA);
        h.setForeground(BRANCO);
        h.setReorderingAllowed(false);
    }

    /** Renderizador que alinha à direita e colore valores negativos/despesas. */
    public static DefaultTableCellRenderer rendererValor() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                super.setValue(value);
                String s = value == null ? "" : value.toString();
                setForeground(s.startsWith("-") ? VERMELHO : TEXTO);
            }
        };
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        return r;
    }
}
