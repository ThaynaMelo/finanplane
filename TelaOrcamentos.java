package br.com.finanplane.view;

import br.com.finanplane.dao.CategoriaDAO;
import br.com.finanplane.dao.OrcamentoDAO;
import br.com.finanplane.model.Categoria;
import br.com.finanplane.model.Orcamento;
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
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Definição de limites mensais por categoria e acompanhamento do gasto. */
public class TelaOrcamentos extends JDialog {

    private final OrcamentoDAO orcamentoDAO = new OrcamentoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final JComboBox<String> cbMes = new JComboBox<>(Formatador.MESES);
    private final JComboBox<Integer> cbAno = new JComboBox<>();
    private final JComboBox<Categoria> cbCategoria = new JComboBox<>();
    private final JTextField txtLimite = new JTextField(10);
    private final JLabel lblResumo = new JLabel();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Categoria", "Limite", "Gasto", "Disponível", "% usado"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 4 ? Integer.class : String.class;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Orcamento> orcamentos = new ArrayList<>();

    public TelaOrcamentos(Window dono) {
        super(dono, "Orçamentos mensais", ModalityType.APPLICATION_MODAL);
        setSize(820, 500);
        montarTela();
        listar();
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        int anoAtual = LocalDate.now().getYear();
        for (int a = anoAtual - 2; a <= anoAtual + 1; a++) {
            cbAno.addItem(a);
        }
        cbAno.setSelectedItem(anoAtual);
        cbMes.setSelectedIndex(YearMonth.now().getMonthValue() - 1);
        cbMes.addActionListener(e -> listar());
        cbAno.addActionListener(e -> listar());

        try {
            for (Categoria c : categoriaDAO.listarPorTipo(Sessao.getIdUsuario(), TipoLancamento.DESPESA)) {
                cbCategoria.addItem(c);
            }
        } catch (SQLException ex) {
            erro(ex);
        }

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        topo.setBorder(BorderFactory.createTitledBorder("Período e novo limite"));
        topo.add(new JLabel("Mês:"));
        topo.add(cbMes);
        topo.add(new JLabel("Ano:"));
        topo.add(cbAno);
        topo.add(new JLabel("   Categoria:"));
        topo.add(cbCategoria);
        topo.add(new JLabel("Limite (R$):"));
        topo.add(txtLimite);
        JButton btnSalvar = Estilo.botao("Definir", Estilo.VERDE);
        btnSalvar.addActionListener(e -> salvar());
        topo.add(btnSalvar);
        getRootPane().setDefaultButton(btnSalvar);

        Estilo.configurarTabela(tabela);
        tabela.setAutoCreateRowSorter(false);
        tabela.getColumnModel().getColumn(3).setCellRenderer(Estilo.rendererValor());
        tabela.getColumnModel().getColumn(4).setCellRenderer(new BarraRenderer());

        JPanel rodape = new JPanel(new BorderLayout());
        lblResumo.setFont(Estilo.SUBTITULO);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnExcluir = Estilo.botao("Excluir", Estilo.VERMELHO);
        JButton btnFechar = Estilo.botao("Fechar", Estilo.CINZA);
        btnExcluir.addActionListener(e -> excluir());
        btnFechar.addActionListener(e -> dispose());
        botoes.add(btnExcluir);
        botoes.add(btnFechar);
        rodape.add(lblResumo, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raiz.add(topo, BorderLayout.NORTH);
        raiz.add(new JScrollPane(tabela), BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private int mes() {
        return cbMes.getSelectedIndex() + 1;
    }

    private int ano() {
        return (Integer) cbAno.getSelectedItem();
    }

    private void listar() {
        try {
            orcamentos = orcamentoDAO.listarPorMes(Sessao.getIdUsuario(), mes(), ano());
            modelo.setRowCount(0);
            int estourados = 0;
            BigDecimal totalLimite = BigDecimal.ZERO;
            BigDecimal totalGasto = BigDecimal.ZERO;
            for (Orcamento o : orcamentos) {
                modelo.addRow(new Object[]{o.getCategoria().getNome(), Formatador.moeda(o.getValorLimite()),
                    Formatador.moeda(o.getValorGasto()), Formatador.moeda(o.getSaldo()), o.getPercentualUsado()});
                if (o.isEstourado()) {
                    estourados++;
                }
                totalLimite = totalLimite.add(o.getValorLimite());
                totalGasto = totalGasto.add(o.getValorGasto());
            }
            lblResumo.setText(String.format("Total orçado: %s  |  Gasto: %s  |  Categorias acima do limite: %d",
                    Formatador.moeda(totalLimite), Formatador.moeda(totalGasto), estourados));
            lblResumo.setForeground(estourados > 0 ? Estilo.VERMELHO : Estilo.TEXTO);
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void salvar() {
        Categoria cat = (Categoria) cbCategoria.getSelectedItem();
        if (cat == null) {
            JOptionPane.showMessageDialog(this, "Cadastre uma categoria de despesa primeiro.");
            return;
        }
        try {
            BigDecimal limite = Formatador.parseValor(txtLimite.getText());
            if (limite.signum() <= 0) {
                throw new IllegalArgumentException("O limite deve ser maior que zero.");
            }
            Orcamento o = new Orcamento();
            o.setIdUsuario(Sessao.getIdUsuario());
            o.setCategoria(cat);
            o.setMes(mes());
            o.setAno(ano());
            o.setValorLimite(limite);
            orcamentoDAO.salvar(o);
            txtLimite.setText("");
            listar();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um orçamento na tabela.");
            return;
        }
        Orcamento o = orcamentos.get(linha);
        int r = JOptionPane.showConfirmDialog(this, "Remover o limite de " + o.getCategoria().getNome() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            try {
                orcamentoDAO.excluir(o.getId(), Sessao.getIdUsuario());
                listar();
            } catch (SQLException ex) {
                erro(ex);
            }
        }
    }

    private void erro(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Erro no banco de dados: " + ex.getMessage(), "Erro",
                JOptionPane.ERROR_MESSAGE);
    }

    /** Mostra o percentual como barra de progresso colorida. */
    private static class BarraRenderer extends JProgressBar implements TableCellRenderer {
        BarraRenderer() {
            super(0, 100);
            setStringPainted(true);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco,
                                                                int linha, int col) {
            int p = v == null ? 0 : (Integer) v;
            setValue(Math.min(p, 100));
            setString(p + "%");
            setForeground(p > 100 ? Estilo.VERMELHO : p >= 80 ? Estilo.AMARELO : Estilo.VERDE);
            return this;
        }
    }
}
