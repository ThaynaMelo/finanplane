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
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/** Formulário de inclusão/alteração de um lançamento. */
public class FormLancamento extends JDialog {

    private static final String[] FORMAS = {"PIX", "Dinheiro", "Cartão de débito", "Cartão de crédito",
        "Boleto", "Transferência", "Débito automático"};

    private final JComboBox<TipoLancamento> cbTipo = new JComboBox<>(TipoLancamento.values());
    private final JComboBox<Categoria> cbCategoria = new JComboBox<>();
    private final JTextField txtDescricao = new JTextField(25);
    private final JTextField txtValor = new JTextField(25);
    private final JTextField txtData = new JTextField(25);
    private final JComboBox<String> cbForma = new JComboBox<>(FORMAS);
    private final JTextField txtObs = new JTextField(25);

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final LancamentoDAO lancamentoDAO = new LancamentoDAO();
    private final Lancamento lancamento;
    private boolean salvo;

    public FormLancamento(Window dono, Lancamento lancamento) {
        super(dono, lancamento == null ? "Novo lançamento" : "Editar lançamento", ModalityType.APPLICATION_MODAL);
        this.lancamento = lancamento;
        montarTela();
        if (lancamento == null) {
            cbTipo.setSelectedItem(TipoLancamento.DESPESA);
            txtData.setText(Formatador.data(LocalDate.now()));
        } else {
            cbTipo.setSelectedItem(lancamento.getTipo());
            carregarCategorias();
            cbCategoria.setSelectedItem(lancamento.getCategoria());
            txtDescricao.setText(lancamento.getDescricao());
            txtValor.setText(Formatador.valorEditavel(lancamento.getValor()));
            txtData.setText(Formatador.data(lancamento.getData()));
            cbForma.setSelectedItem(lancamento.getFormaPagamento());
            txtObs.setText(lancamento.getObservacao());
        }
        pack();
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        cbForma.setEditable(true);
        cbTipo.addActionListener(e -> carregarCategorias());
        carregarCategorias();

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        Object[][] campos = {
            {"Tipo*", cbTipo}, {"Categoria*", cbCategoria}, {"Descrição*", txtDescricao},
            {"Valor (R$)*", txtValor}, {"Data (dd/mm/aaaa)*", txtData},
            {"Forma de pagamento", cbForma}, {"Observação", txtObs}
        };
        for (int i = 0; i < campos.length; i++) {
            JLabel l = new JLabel((String) campos[i][0]);
            l.setLabelFor((Component) campos[i][1]);
            g.gridx = 0; g.gridy = i; g.weightx = 0;
            p.add(l, g);
            g.gridx = 1; g.weightx = 1;
            p.add((Component) campos[i][1], g);
        }

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSalvar = Estilo.botao("Salvar", Estilo.VERDE);
        JButton btnCancelar = Estilo.botao("Cancelar", Estilo.CINZA);
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        getRootPane().setDefaultButton(btnSalvar);

        add(p, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
    }

    /** Lista só as categorias compatíveis com o tipo escolhido. */
    private void carregarCategorias() {
        cbCategoria.removeAllItems();
        try {
            for (Categoria c : categoriaDAO.listarPorTipo(Sessao.getIdUsuario(),
                    (TipoLancamento) cbTipo.getSelectedItem())) {
                cbCategoria.addItem(c);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar categorias: " + ex.getMessage());
        }
    }

    private void salvar() {
        try {
            Categoria cat = (Categoria) cbCategoria.getSelectedItem();
            if (cat == null) {
                throw new IllegalArgumentException("Cadastre uma categoria deste tipo antes de lançar.");
            }
            String descricao = txtDescricao.getText().trim();
            if (descricao.isEmpty()) {
                throw new IllegalArgumentException("Informe a descrição.");
            }
            BigDecimal valor = Formatador.parseValor(txtValor.getText());
            if (valor.signum() <= 0) {
                throw new IllegalArgumentException("O valor deve ser maior que zero.");
            }
            LocalDate data = Formatador.parseData(txtData.getText());

            Lancamento l = lancamento != null ? lancamento : new Lancamento();
            l.setIdUsuario(Sessao.getIdUsuario());
            l.setTipo((TipoLancamento) cbTipo.getSelectedItem());
            l.setCategoria(cat);
            l.setDescricao(descricao);
            l.setValor(valor);
            l.setData(data);
            Object forma = cbForma.getSelectedItem();
            l.setFormaPagamento(forma == null ? null : forma.toString());
            l.setObservacao(txtObs.getText().trim().isEmpty() ? null : txtObs.getText().trim());

            if (lancamento == null) {
                lancamentoDAO.inserir(l);
            } else {
                lancamentoDAO.atualizar(l);
            }
            salvo = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSalvo() {
        return salvo;
    }
}
