package br.com.finanplane.view;

import br.com.finanplane.dao.CategoriaDAO;
import br.com.finanplane.model.Categoria;
import br.com.finanplane.model.TipoLancamento;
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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Cadastro de categorias de receita e despesa. */
public class TelaCategorias extends JDialog {

    private final CategoriaDAO dao = new CategoriaDAO();
    private final JTextField txtNome = new JTextField(20);
    private final JComboBox<TipoLancamento> cbTipo = new JComboBox<>(TipoLancamento.values());
    private final JTextField txtDescricao = new JTextField(20);
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Nome", "Tipo", "Descrição"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Categoria> categorias = new ArrayList<>();
    private Categoria emEdicao;

    public TelaCategorias(Window dono) {
        super(dono, "Categorias", ModalityType.APPLICATION_MODAL);
        setSize(760, 480);
        montarTela();
        listar();
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados da categoria"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;
        g.gridx = 0; form.add(new JLabel("Nome*"), g);
        g.gridx = 1; g.weightx = 1; form.add(txtNome, g);
        g.gridx = 2; g.weightx = 0; form.add(new JLabel("Tipo*"), g);
        g.gridx = 3; form.add(cbTipo, g);
        g.gridy = 1;
        g.gridx = 0; form.add(new JLabel("Descrição"), g);
        g.gridx = 1; g.gridwidth = 3; g.weightx = 1; form.add(txtDescricao, g);

        JPanel botoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSalvar = Estilo.botao("Salvar", Estilo.VERDE);
        JButton btnLimpar = Estilo.botao("Limpar", Estilo.CINZA);
        btnSalvar.addActionListener(e -> salvar());
        btnLimpar.addActionListener(e -> limpar());
        botoesForm.add(btnLimpar);
        botoesForm.add(btnSalvar);
        g.gridy = 2; g.gridx = 0; g.gridwidth = 4;
        form.add(botoesForm, g);
        getRootPane().setDefaultButton(btnSalvar);

        Estilo.configurarTabela(tabela);
        tabela.setAutoCreateRowSorter(false);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                carregarNoFormulario(categorias.get(tabela.getSelectedRow()));
            }
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnExcluir = Estilo.botao("Excluir", Estilo.VERMELHO);
        JButton btnFechar = Estilo.botao("Fechar", Estilo.CINZA);
        btnExcluir.addActionListener(e -> excluir());
        btnFechar.addActionListener(e -> dispose());
        botoes.add(btnExcluir);
        botoes.add(btnFechar);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raiz.add(form, BorderLayout.NORTH);
        raiz.add(new JScrollPane(tabela), BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private void listar() {
        try {
            categorias = dao.listarPorUsuario(Sessao.getIdUsuario());
            modelo.setRowCount(0);
            for (Categoria c : categorias) {
                modelo.addRow(new Object[]{c.getNome(), c.getTipo(), c.getDescricao()});
            }
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void carregarNoFormulario(Categoria c) {
        emEdicao = c;
        txtNome.setText(c.getNome());
        cbTipo.setSelectedItem(c.getTipo());
        txtDescricao.setText(c.getDescricao());
    }

    private void limpar() {
        emEdicao = null;
        tabela.clearSelection();
        txtNome.setText("");
        txtDescricao.setText("");
        cbTipo.setSelectedIndex(0);
        txtNome.requestFocus();
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome da categoria.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Categoria c = emEdicao != null ? emEdicao : new Categoria();
            c.setIdUsuario(Sessao.getIdUsuario());
            c.setNome(nome);
            c.setTipo((TipoLancamento) cbTipo.getSelectedItem());
            c.setDescricao(txtDescricao.getText().trim());
            if (emEdicao == null) {
                dao.inserir(c);
            } else {
                dao.atualizar(c);
            }
            limpar();
            listar();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Já existe uma categoria com este nome e tipo.",
                        "Atenção", JOptionPane.WARNING_MESSAGE);
            } else {
                erro(ex);
            }
        }
    }

    private void excluir() {
        if (emEdicao == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria na tabela.");
            return;
        }
        try {
            int qtd = dao.contarLancamentos(emEdicao.getId());
            if (qtd > 0) {
                JOptionPane.showMessageDialog(this, "Não é possível excluir: existem " + qtd
                        + " lançamento(s) nesta categoria.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int r = JOptionPane.showConfirmDialog(this, "Excluir a categoria \"" + emEdicao.getNome() + "\"?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                dao.excluir(emEdicao.getId(), Sessao.getIdUsuario());
                limpar();
                listar();
            }
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void erro(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Erro no banco de dados: " + ex.getMessage(), "Erro",
                JOptionPane.ERROR_MESSAGE);
    }
}
