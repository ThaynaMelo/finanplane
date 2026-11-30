package br.com.finanplane.view;

import br.com.finanplane.dao.CategoriaDAO;
import br.com.finanplane.dao.LancamentoDAO;
import br.com.finanplane.model.Categoria;
import br.com.finanplane.model.Lancamento;
import br.com.finanplane.model.TipoLancamento;
import br.com.finanplane.util.Formatador;
import br.com.finanplane.util.Sessao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Consulta e manutenção dos lançamentos (RF - cadastrar, editar, excluir e filtrar). */
public class TelaLancamentos extends JDialog {

    private final LancamentoDAO lancamentoDAO = new LancamentoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final JComboBox<String> cbMes = new JComboBox<>();
    private final JComboBox<Integer> cbAno = new JComboBox<>();
    private final JComboBox<Object> cbTipo = new JComboBox<>(new Object[]{"Todos", TipoLancamento.RECEITA, TipoLancamento.DESPESA});
    private final JComboBox<Object> cbCategoria = new JComboBox<>();
    private final JTextField txtBusca = new JTextField(14);
    private final JLabel lblTotais = new JLabel();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Data", "Descrição", "Categoria", "Tipo", "Pagamento", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Lancamento> lancamentos = new ArrayList<>();

    public TelaLancamentos(Window dono) {
        super(dono, "Lançamentos", ModalityType.APPLICATION_MODAL);
        setSize(980, 580);
        montarTela();
        carregarCategorias();
        consultar();
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        cbMes.addItem("Todos os meses");
        for (String m : Formatador.MESES) {
            cbMes.addItem(m);
        }
        int anoAtual = LocalDate.now().getYear();
        for (int a = anoAtual - 3; a <= anoAtual + 1; a++) {
            cbAno.addItem(a);
        }
        cbMes.setSelectedIndex(YearMonth.now().getMonthValue());
        cbAno.setSelectedItem(anoAtual);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filtros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        filtros.add(new JLabel("Mês:"));
        filtros.add(cbMes);
        filtros.add(new JLabel("Ano:"));
        filtros.add(cbAno);
        filtros.add(new JLabel("Tipo:"));
        filtros.add(cbTipo);
        filtros.add(new JLabel("Categoria:"));
        filtros.add(cbCategoria);
        filtros.add(new JLabel("Descrição:"));
        filtros.add(txtBusca);
        JButton btnFiltrar = Estilo.botao("Filtrar");
        btnFiltrar.addActionListener(e -> consultar());
        filtros.add(btnFiltrar);
        getRootPane().setDefaultButton(btnFiltrar);

        Estilo.configurarTabela(tabela);
        tabela.setAutoCreateRowSorter(false); // mantém o índice da linha igual ao da lista
        tabela.getColumnModel().getColumn(5).setCellRenderer(Estilo.rendererValor());
        tabela.getColumnModel().getColumn(1).setPreferredWidth(250);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editar();
                }
            }
        });

        JPanel rodape = new JPanel(new BorderLayout());
        lblTotais.setFont(Estilo.SUBTITULO);
        lblTotais.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNovo = Estilo.botao("Novo", Estilo.VERDE);
        JButton btnEditar = Estilo.botao("Editar");
        JButton btnExcluir = Estilo.botao("Excluir", Estilo.VERMELHO);
        JButton btnFechar = Estilo.botao("Fechar", Estilo.CINZA);
        btnNovo.addActionListener(e -> novo());
        btnEditar.addActionListener(e -> editar());
        btnExcluir.addActionListener(e -> excluir());
        btnFechar.addActionListener(e -> dispose());
        botoes.add(btnNovo);
        botoes.add(btnEditar);
        botoes.add(btnExcluir);
        botoes.add(btnFechar);
        rodape.add(lblTotais, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raiz.add(filtros, BorderLayout.NORTH);
        raiz.add(new JScrollPane(tabela), BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private void carregarCategorias() {
        cbCategoria.removeAllItems();
        cbCategoria.addItem("Todas");
        try {
            for (Categoria c : categoriaDAO.listarPorUsuario(Sessao.getIdUsuario())) {
                cbCategoria.addItem(c);
            }
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void consultar() {
        LocalDate inicio = null;
        LocalDate fim = null;
        int ano = (Integer) cbAno.getSelectedItem();
        if (cbMes.getSelectedIndex() > 0) {
            YearMonth ym = YearMonth.of(ano, cbMes.getSelectedIndex());
            inicio = ym.atDay(1);
            fim = ym.atEndOfMonth();
        } else {
            inicio = LocalDate.of(ano, 1, 1);
            fim = LocalDate.of(ano, 12, 31);
        }
        TipoLancamento tipo = cbTipo.getSelectedItem() instanceof TipoLancamento t ? t : null;
        Integer idCat = cbCategoria.getSelectedItem() instanceof Categoria c ? c.getId() : null;

        try {
            lancamentos = lancamentoDAO.consultar(Sessao.getIdUsuario(), inicio, fim, tipo, idCat, txtBusca.getText());
            modelo.setRowCount(0);
            BigDecimal receitas = BigDecimal.ZERO;
            BigDecimal despesas = BigDecimal.ZERO;
            for (Lancamento l : lancamentos) {
                modelo.addRow(new Object[]{Formatador.data(l.getData()), l.getDescricao(),
                    l.getCategoria().getNome(), l.getTipo(), l.getFormaPagamento(),
                    Formatador.moeda(l.getValorComSinal())});
                if (l.getTipo() == TipoLancamento.RECEITA) {
                    receitas = receitas.add(l.getValor());
                } else {
                    despesas = despesas.add(l.getValor());
                }
            }
            lblTotais.setText(String.format("%d lançamento(s)   |   Receitas: %s   Despesas: %s   Saldo: %s",
                    lancamentos.size(), Formatador.moeda(receitas), Formatador.moeda(despesas),
                    Formatador.moeda(receitas.subtract(despesas))));
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private Lancamento selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um lançamento na tabela.");
            return null;
        }
        return lancamentos.get(linha);
    }

    private void novo() {
        FormLancamento f = new FormLancamento(this, null);
        f.setVisible(true);
        if (f.isSalvo()) {
            consultar();
        }
    }

    private void editar() {
        Lancamento l = selecionado();
        if (l != null) {
            FormLancamento f = new FormLancamento(this, l);
            f.setVisible(true);
            if (f.isSalvo()) {
                consultar();
            }
        }
    }

    private void excluir() {
        Lancamento l = selecionado();
        if (l == null) {
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "Excluir o lançamento \"" + l.getDescricao() + "\" de " + Formatador.moeda(l.getValor()) + "?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            try {
                lancamentoDAO.excluir(l.getId(), Sessao.getIdUsuario());
                consultar();
            } catch (SQLException ex) {
                erro(ex);
            }
        }
    }

    private void erro(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Erro no banco de dados: " + ex.getMessage(), "Erro",
                JOptionPane.ERROR_MESSAGE);
    }
}
