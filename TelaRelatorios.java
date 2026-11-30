package br.com.finanplane.view;

import br.com.finanplane.dao.LancamentoDAO;
import br.com.finanplane.model.Lancamento;
import br.com.finanplane.model.TipoLancamento;
import br.com.finanplane.service.PrevisaoService;
import br.com.finanplane.util.Formatador;
import br.com.finanplane.util.Sessao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Relatório do mês (despesas por categoria) e previsão de gastos do mês seguinte. */
public class TelaRelatorios extends JDialog {

    private final LancamentoDAO lancamentoDAO = new LancamentoDAO();
    private final PrevisaoService previsaoService = new PrevisaoService();

    private final JComboBox<String> cbMes = new JComboBox<>(Formatador.MESES);
    private final JComboBox<Integer> cbAno = new JComboBox<>();
    private final JLabel lblReceitas = new JLabel();
    private final JLabel lblDespesas = new JLabel();
    private final JLabel lblSaldo = new JLabel();
    private final GraficoBarras grafico = new GraficoBarras();
    private final DefaultTableModel modeloPrevisao = new DefaultTableModel(
            new Object[]{"Categoria", "Média mensal prevista"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JLabel lblPrevisao = new JLabel();

    public TelaRelatorios(Window dono) {
        super(dono, "Relatórios e previsão de gastos", ModalityType.APPLICATION_MODAL);
        setSize(980, 600);
        montarTela();
        gerar();
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        int anoAtual = LocalDate.now().getYear();
        for (int a = anoAtual - 3; a <= anoAtual; a++) {
            cbAno.addItem(a);
        }
        cbAno.setSelectedItem(anoAtual);
        cbMes.setSelectedIndex(YearMonth.now().getMonthValue() - 1);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        topo.add(new JLabel("Mês de referência:"));
        topo.add(cbMes);
        topo.add(cbAno);
        JButton btnGerar = Estilo.botao("Gerar relatório");
        btnGerar.addActionListener(e -> gerar());
        JButton btnCsv = Estilo.botao("Exportar CSV", Estilo.VERDE);
        btnCsv.addActionListener(e -> exportarCsv());
        topo.add(btnGerar);
        topo.add(btnCsv);

        // Resumo do mês
        JPanel resumo = new JPanel(new GridLayout(1, 3, 10, 0));
        resumo.add(caixa("Receitas", lblReceitas, Estilo.VERDE));
        resumo.add(caixa("Despesas", lblDespesas, Estilo.VERMELHO));
        resumo.add(caixa("Saldo do mês", lblSaldo, Estilo.PRIMARIA));

        JPanel esquerda = new JPanel(new BorderLayout(0, 8));
        esquerda.add(resumo, BorderLayout.NORTH);
        grafico.setBorder(BorderFactory.createTitledBorder("Despesas por categoria no mês"));
        esquerda.add(grafico, BorderLayout.CENTER);

        // Previsão
        JTable tabela = new JTable(modeloPrevisao);
        Estilo.configurarTabela(tabela);
        tabela.getColumnModel().getColumn(1).setCellRenderer(Estilo.rendererValor());
        JPanel direita = new JPanel(new BorderLayout(0, 8));
        direita.setBorder(BorderFactory.createTitledBorder("Previsão do próximo mês (média dos últimos 3 meses)"));
        direita.setPreferredSize(new Dimension(360, 0));
        lblPrevisao.setFont(Estilo.NORMAL);
        lblPrevisao.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        direita.add(lblPrevisao, BorderLayout.NORTH);
        direita.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(10, 0));
        centro.add(esquerda, BorderLayout.CENTER);
        centro.add(direita, BorderLayout.EAST);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel caixa(String titulo, JLabel valor, Color cor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Estilo.BRANCO);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, cor),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel t = new JLabel(titulo);
        t.setForeground(Estilo.CINZA);
        valor.setFont(Estilo.VALOR);
        p.add(t, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    private YearMonth referencia() {
        return YearMonth.of((Integer) cbAno.getSelectedItem(), cbMes.getSelectedIndex() + 1);
    }

    private void gerar() {
        int id = Sessao.getIdUsuario();
        YearMonth ref = referencia();
        LocalDate inicio = ref.atDay(1);
        LocalDate fim = ref.atEndOfMonth();
        try {
            BigDecimal rec = lancamentoDAO.somar(id, TipoLancamento.RECEITA, inicio, fim);
            BigDecimal desp = lancamentoDAO.somar(id, TipoLancamento.DESPESA, inicio, fim);
            BigDecimal saldo = rec.subtract(desp);
            lblReceitas.setText(Formatador.moeda(rec));
            lblDespesas.setText(Formatador.moeda(desp));
            lblSaldo.setText(Formatador.moeda(saldo));
            lblSaldo.setForeground(saldo.signum() < 0 ? Estilo.VERMELHO : Estilo.TEXTO);
            grafico.setDados(lancamentoDAO.despesasPorCategoria(id, inicio, fim));

            PrevisaoService.Previsao p = previsaoService.prever(id, ref, 3);
            String mesPrev = Formatador.MESES[p.mesPrevisto.getMonthValue() - 1] + "/" + p.mesPrevisto.getYear();
            lblPrevisao.setText("<html><b>" + mesPrev + "</b><br>"
                    + "Receita prevista: " + Formatador.moeda(p.receitaPrevista) + "<br>"
                    + "Despesa prevista: " + Formatador.moeda(p.despesaPrevista) + "<br>"
                    + "<b>Saldo previsto: " + Formatador.moeda(p.saldoPrevisto) + "</b></html>");
            modeloPrevisao.setRowCount(0);
            p.despesaPorCategoria.forEach((cat, v) -> modeloPrevisao.addRow(new Object[]{cat, Formatador.moeda(v)}));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar relatório: " + ex.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Exporta os lançamentos do mês selecionado para um arquivo CSV (abre no Excel). */
    private void exportarCsv() {
        YearMonth ref = referencia();
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(String.format("finanplane_%d-%02d.csv", ref.getYear(), ref.getMonthValue())));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            List<Lancamento> lista = lancamentoDAO.consultar(Sessao.getIdUsuario(), ref.atDay(1),
                    ref.atEndOfMonth(), null, null, null);
            try (PrintWriter pw = new PrintWriter(fc.getSelectedFile(), StandardCharsets.UTF_8)) {
                pw.print('﻿'); // BOM para o Excel reconhecer acentos
                pw.println("Data;Descrição;Categoria;Tipo;Forma de pagamento;Valor");
                for (Lancamento l : lista) {
                    pw.printf("%s;%s;%s;%s;%s;%s%n", Formatador.data(l.getData()), l.getDescricao(),
                            l.getCategoria().getNome(), l.getTipo(),
                            l.getFormaPagamento() == null ? "" : l.getFormaPagamento(),
                            Formatador.valorEditavel(l.getValorComSinal()));
                }
            }
            JOptionPane.showMessageDialog(this, lista.size() + " lançamento(s) exportado(s) para\n"
                    + fc.getSelectedFile().getAbsolutePath());
        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao exportar: " + ex.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Gráfico de barras horizontais desenhado com Java2D. */
    private static class GraficoBarras extends JPanel {
        private Map<String, BigDecimal> dados = new LinkedHashMap<>();

        GraficoBarras() {
            setBackground(Estilo.BRANCO);
        }

        void setDados(Map<String, BigDecimal> dados) {
            this.dados = dados;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(Estilo.NORMAL);
            if (dados.isEmpty()) {
                g.setColor(Estilo.CINZA);
                g.drawString("Sem despesas neste mês.", 20, 40);
                return;
            }
            BigDecimal max = dados.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
            int x0 = 130;
            int y = 35;
            int altura = Math.max(18, Math.min(32, (getHeight() - 50) / dados.size() - 8));
            int larguraMax = getWidth() - x0 - 120;
            for (Map.Entry<String, BigDecimal> e : dados.entrySet()) {
                int largura = (int) (e.getValue().doubleValue() / max.doubleValue() * larguraMax);
                g.setColor(Estilo.TEXTO);
                g.drawString(e.getKey(), 15, y + altura / 2 + 5);
                g.setColor(Estilo.SECUNDARIA);
                g.fillRoundRect(x0, y, Math.max(largura, 2), altura, 6, 6);
                g.setColor(Estilo.TEXTO);
                g.drawString(Formatador.moeda(e.getValue()), x0 + largura + 8, y + altura / 2 + 5);
                y += altura + 8;
            }
        }
    }
}
