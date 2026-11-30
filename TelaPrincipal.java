package br.com.finanplane.view;

import br.com.finanplane.dao.LancamentoDAO;
import br.com.finanplane.model.Lancamento;
import br.com.finanplane.model.TipoLancamento;
import br.com.finanplane.service.PrevisaoService;
import br.com.finanplane.util.Formatador;
import br.com.finanplane.util.Sessao;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;

/** Tela principal com painel-resumo (dashboard) e menu lateral. */
public class TelaPrincipal extends JFrame {

    private final LancamentoDAO lancamentoDAO = new LancamentoDAO();
    private final PrevisaoService previsaoService = new PrevisaoService();

    private final JLabel lblSaldo = valorLabel();
    private final JLabel lblReceitas = valorLabel();
    private final JLabel lblDespesas = valorLabel();
    private final JLabel lblPrevisao = valorLabel();
    private final JLabel lblBoasVindas = new JLabel();
    private final DefaultTableModel modeloRecentes = new DefaultTableModel(
            new Object[]{"Data", "Descrição", "Categoria", "Tipo", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    public TelaPrincipal() {
        super("FinanPlane - Controle Financeiro");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 620));
        montarTela();
        atualizarPainel();
        setLocationRelativeTo(null);
    }

    private static JLabel valorLabel() {
        JLabel l = new JLabel("R$ 0,00");
        l.setFont(Estilo.VALOR);
        return l;
    }

    private void montarTela() {
        // ----- Menu lateral -----
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Estilo.PRIMARIA);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        JLabel logo = new JLabel("FinanPlane");
        logo.setFont(Estilo.TITULO);
        logo.setForeground(Estilo.BRANCO);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(logo);
        menu.add(Box.createVerticalStrut(25));

        adicionarMenu(menu, "Painel", e -> atualizarPainel());
        adicionarMenu(menu, "Lançamentos", e -> abrir(new TelaLancamentos(this)));
        adicionarMenu(menu, "Categorias", e -> abrir(new TelaCategorias(this)));
        adicionarMenu(menu, "Orçamentos", e -> abrir(new TelaOrcamentos(this)));
        adicionarMenu(menu, "Metas", e -> abrir(new TelaMetas(this)));
        adicionarMenu(menu, "Relatórios e previsão", e -> abrir(new TelaRelatorios(this)));
        adicionarMenu(menu, "Meu perfil", e -> {
            abrir(new TelaCadastroUsuario(this, Sessao.getUsuario()));
            lblBoasVindas.setText("Olá, " + Sessao.getUsuario().getNome() + "!");
        });
        menu.add(Box.createVerticalGlue());
        adicionarMenu(menu, "Sair", e -> sair());

        // ----- Conteúdo -----
        JPanel conteudo = new JPanel(new BorderLayout(0, 15));
        conteudo.setBackground(Estilo.FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        lblBoasVindas.setText("Olá, " + Sessao.getUsuario().getNome() + "!");
        lblBoasVindas.setFont(Estilo.TITULO);
        lblBoasVindas.setForeground(Estilo.PRIMARIA);

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setOpaque(false);
        cards.add(card("Saldo geral", lblSaldo, Estilo.PRIMARIA));
        cards.add(card("Receitas do mês", lblReceitas, Estilo.VERDE));
        cards.add(card("Despesas do mês", lblDespesas, Estilo.VERMELHO));
        cards.add(card("Saldo previsto (próx. mês)", lblPrevisao, Estilo.AMARELO));

        JPanel topo = new JPanel(new BorderLayout(0, 15));
        topo.setOpaque(false);
        topo.add(lblBoasVindas, BorderLayout.NORTH);
        topo.add(cards, BorderLayout.CENTER);

        JTable tabela = new JTable(modeloRecentes);
        Estilo.configurarTabela(tabela);
        tabela.getColumnModel().getColumn(4).setCellRenderer(Estilo.rendererValor());
        JPanel painelTabela = new JPanel(new BorderLayout());
        painelTabela.setBackground(Estilo.BRANCO);
        painelTabela.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblRecentes = new JLabel("Últimos lançamentos");
        lblRecentes.setFont(Estilo.SUBTITULO);
        lblRecentes.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        painelTabela.add(lblRecentes, BorderLayout.NORTH);
        painelTabela.add(new JScrollPane(tabela), BorderLayout.CENTER);

        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(painelTabela, BorderLayout.CENTER);

        getContentPane().add(menu, BorderLayout.WEST);
        getContentPane().add(conteudo, BorderLayout.CENTER);
    }

    private void adicionarMenu(JPanel menu, String texto, java.awt.event.ActionListener acao) {
        JButton b = Estilo.botao(texto, Estilo.SECUNDARIA);
        b.setMaximumSize(new Dimension(200, 38));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(acao);
        menu.add(b);
        menu.add(Box.createVerticalStrut(8));
    }

    private JPanel card(String titulo, JLabel valor, Color cor) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Estilo.BRANCO);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, cor),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel t = new JLabel(titulo);
        t.setForeground(Estilo.CINZA);
        t.setFont(Estilo.NORMAL);
        p.add(t, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    /** Abre uma janela modal e, ao fechar, recarrega os indicadores. */
    private void abrir(JDialog dialogo) {
        dialogo.setVisible(true);
        atualizarPainel();
    }

    /** Recarrega os indicadores a partir do banco de dados. */
    public final void atualizarPainel() {
        int id = Sessao.getIdUsuario();
        YearMonth mesAtual = YearMonth.now();
        LocalDate inicio = mesAtual.atDay(1);
        LocalDate fim = mesAtual.atEndOfMonth();
        try {
            BigDecimal saldo = lancamentoDAO.saldoGeral(id);
            lblSaldo.setText(Formatador.moeda(saldo));
            lblSaldo.setForeground(saldo.signum() < 0 ? Estilo.VERMELHO : Estilo.TEXTO);
            lblReceitas.setText(Formatador.moeda(lancamentoDAO.somar(id, TipoLancamento.RECEITA, inicio, fim)));
            lblDespesas.setText(Formatador.moeda(lancamentoDAO.somar(id, TipoLancamento.DESPESA, inicio, fim)));

            PrevisaoService.Previsao prev = previsaoService.prever(id, mesAtual, 3);
            lblPrevisao.setText(Formatador.moeda(prev.saldoPrevisto));
            lblPrevisao.setForeground(prev.saldoPrevisto.signum() < 0 ? Estilo.VERMELHO : Estilo.TEXTO);

            modeloRecentes.setRowCount(0);
            for (Lancamento l : lancamentoDAO.listarRecentes(id, 15)) {
                modeloRecentes.addRow(new Object[]{
                    Formatador.data(l.getData()), l.getDescricao(), l.getCategoria().getNome(),
                    l.getTipo(), Formatador.moeda(l.getValorComSinal())});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar o painel: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sair() {
        int r = JOptionPane.showConfirmDialog(this, "Deseja sair da sua conta?", "Sair",
                JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            Sessao.encerrar();
            dispose();
            new TelaLogin().setVisible(true);
        }
    }
}
