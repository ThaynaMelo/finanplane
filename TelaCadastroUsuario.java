package br.com.finanplane.view;

import br.com.finanplane.dao.UsuarioDAO;
import br.com.finanplane.model.Usuario;
import br.com.finanplane.util.Formatador;
import br.com.finanplane.util.Sessao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Cadastro de novo usuário (usuario == null) ou edição do perfil do usuário logado.
 */
public class TelaCadastroUsuario extends JDialog {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtEmail = new JTextField(25);
    private final JTextField txtRenda = new JTextField(25);
    private final JPasswordField txtSenha = new JPasswordField(25);
    private final JPasswordField txtConfirma = new JPasswordField(25);
    private final UsuarioDAO dao = new UsuarioDAO();
    private final Usuario usuario;

    public TelaCadastroUsuario(Window dono, Usuario usuario) {
        super(dono, usuario == null ? "Cadastro de usuário" : "Meu perfil", ModalityType.APPLICATION_MODAL);
        this.usuario = usuario;
        montarTela();
        if (usuario != null) {
            txtNome.setText(usuario.getNome());
            txtEmail.setText(usuario.getEmail());
            txtRenda.setText(Formatador.valorEditavel(usuario.getRendaMensal()));
        }
        pack();
        setLocationRelativeTo(dono);
    }

    private void montarTela() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        String rotuloSenha = usuario == null ? "Senha*" : "Nova senha (opcional)";
        Object[][] campos = {
            {"Nome*", txtNome}, {"E-mail*", txtEmail}, {"Renda mensal (R$)", txtRenda},
            {rotuloSenha, txtSenha}, {"Confirmar senha", txtConfirma}
        };
        for (int i = 0; i < campos.length; i++) {
            JLabel l = new JLabel((String) campos[i][0]);
            l.setLabelFor((java.awt.Component) campos[i][1]);
            g.gridx = 0; g.gridy = i; g.weightx = 0;
            p.add(l, g);
            g.gridx = 1; g.weightx = 1;
            p.add((java.awt.Component) campos[i][1], g);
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

    private void salvar() {
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim().toLowerCase();
        String senha = new String(txtSenha.getPassword());
        String confirma = new String(txtConfirma.getPassword());

        try {
            if (nome.length() < 3) {
                throw new IllegalArgumentException("Informe o nome completo (mínimo 3 caracteres).");
            }
            if (!EMAIL.matcher(email).matches()) {
                throw new IllegalArgumentException("E-mail inválido.");
            }
            BigDecimal renda = txtRenda.getText().isBlank() ? BigDecimal.ZERO : Formatador.parseValor(txtRenda.getText());
            if (renda.signum() < 0) {
                throw new IllegalArgumentException("A renda não pode ser negativa.");
            }
            boolean trocarSenha = usuario == null || !senha.isEmpty();
            if (trocarSenha) {
                if (senha.length() < 6) {
                    throw new IllegalArgumentException("A senha deve ter pelo menos 6 caracteres.");
                }
                if (!senha.equals(confirma)) {
                    throw new IllegalArgumentException("As senhas não conferem.");
                }
            }
            boolean emailMudou = usuario == null || !email.equalsIgnoreCase(usuario.getEmail());
            if (emailMudou && dao.emailExiste(email)) {
                throw new IllegalArgumentException("Já existe um usuário com este e-mail.");
            }

            if (usuario == null) {
                Usuario novo = new Usuario(nome, email, renda);
                dao.inserir(novo, senha);
                JOptionPane.showMessageDialog(this, "Cadastro realizado! Faça login para continuar.");
            } else {
                usuario.setNome(nome);
                usuario.setEmail(email);
                usuario.setRendaMensal(renda);
                dao.atualizar(usuario);
                if (trocarSenha) {
                    dao.alterarSenha(usuario.getId(), senha);
                }
                Sessao.iniciar(usuario);
                JOptionPane.showMessageDialog(this, "Perfil atualizado com sucesso.");
            }
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
