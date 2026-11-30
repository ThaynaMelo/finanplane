package br.com.finanplane.view;

import br.com.finanplane.dao.MetaDAO;
import br.com.finanplane.model.Meta;
import br.com.finanplane.util.Formatador;
import br.com.finanplane.util.Sessao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Cadastro e acompanhamento de metas de economia. */
public class TelaMetas extends JDialog {

    private final MetaDAO dao = new MetaDAO();
    private final JTextField txtTitulo = new JTextField(20);
    private final JTextField txtObjetivo = new JTextField(10);
    private final JTextField txtAtual = new JTextField(10);
    private final JTextField txtData = new JTextField(10);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Meta", "Objetivo", "Guardado", "Falta", "Prazo", "Concluído"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Meta> metas = new ArrayList<>();
    private Meta emEdicao;

    public TelaMetas(Window dono) {
        super(dono, "Metas de economia", ModalityType.APPLICATION_MODAL);
        setSize(820, 480);
        montarTela();
        listar();
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados da meta"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;
        g.gridx = 0; form.add(new JLabel("Título*"), g);
        g.gridx = 1; g.weightx = 1; form.add(txtTitulo, g);
        g.gridx = 2; g.weightx = 0; form.add(new JLabel("Prazo (dd/mm/aaaa)"), g);
        g.gridx = 3; form.add(txtData, g);
        g.gridy = 1;
        g.gridx = 0; form.add(new JLabel("Valor objetivo (R$)*"), g);
        g.gridx = 1; form.add(txtObjetivo, g);
        g.gridx = 2; form.add(new JLabel("Valor guardado (R$)"), g);
        g.gridx = 3; form.add(txtAtual, g);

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
                carregar(metas.get(tabela.getSelectedRow()));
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
            metas = dao.listarPorUsuario(Sessao.getIdUsuario());
            modelo.setRowCount(0);
            for (Meta m : metas) {
                BigDecimal falta = m.getValorObjetivo().subtract(m.getValorAtual()).max(BigDecimal.ZERO);
                modelo.addRow(new Object[]{m.getTitulo(), Formatador.moeda(m.getValorObjetivo()),
                    Formatador.moeda(m.getValorAtual()), Formatador.moeda(falta),
                    Formatador.data(m.getDataLimite()), m.getPercentualConcluido() + "%"});
            }
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void carregar(Meta m) {
        emEdicao = m;
        txtTitulo.setText(m.getTitulo());
        txtObjetivo.setText(Formatador.valorEditavel(m.getValorObjetivo()));
        txtAtual.setText(Formatador.valorEditavel(m.getValorAtual()));
        txtData.setText(Formatador.data(m.getDataLimite()));
    }

    private void limpar() {
        emEdicao = null;
        tabela.clearSelection();
        txtTitulo.setText("");
        txtObjetivo.setText("");
        txtAtual.setText("");
        txtData.setText("");
    }

    private void salvar() {
        try {
            String titulo = txtTitulo.getText().trim();
            if (titulo.isEmpty()) {
                throw new IllegalArgumentException("Informe o título da meta.");
            }
            BigDecimal objetivo = Formatador.parseValor(txtObjetivo.getText());
            if (objetivo.signum() <= 0) {
                throw new IllegalArgumentException("O valor objetivo deve ser maior que zero.");
            }
            BigDecimal atual = txtAtual.getText().isBlank() ? BigDecimal.ZERO : Formatador.parseValor(txtAtual.getText());
            if (atual.signum() < 0) {
                throw new IllegalArgumentException("O valor guardado não pode ser negativo.");
            }
            LocalDate prazo = txtData.getText().isBlank() ? null : Formatador.parseData(txtData.getText());

            Meta m = emEdicao != null ? emEdicao : new Meta();
            m.setIdUsuario(Sessao.getIdUsuario());
            m.setTitulo(titulo);
            m.setValorObjetivo(objetivo);
            m.setValorAtual(atual);
            m.setDataLimite(prazo);
            if (emEdicao == null) {
                dao.inserir(m);
            } else {
                dao.atualizar(m);
            }
            limpar();
            listar();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            erro(ex);
        }
    }

    private void excluir() {
        if (emEdicao == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma meta na tabela.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Excluir a meta \"" + emEdicao.getTitulo() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            try {
                dao.excluir(emEdicao.getId(), Sessao.getIdUsuario());
                limpar();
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
}
