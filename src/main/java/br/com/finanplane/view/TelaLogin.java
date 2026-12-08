package br.com.finanplane.view;

import br.com.finanplane.dao.UsuarioDAO;
import br.com.finanplane.model.Usuario;
import br.com.finanplane.util.Sessao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/** Tela de acesso ao sistema (RF01 - autenticação). */
public class TelaLogin extends JFrame {

    private final JTextField txtEmail = new JTextField(22);
    private final JPasswordField txtSenha = new JPasswordField(22);
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public TelaLogin() {
        super("FinanPlane - Acesso");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        montarTela();
        pack();
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(Estilo.PRIMARIA);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel logo = new JLabel("FinanPlane", SwingConstants.CENTER);
        logo.setFont(Estilo.TITULO.deriveFont(26f));
        logo.setForeground(Estilo.BRANCO);
        JLabel slogan = new JLabel("Controle financeiro e previsão de gastos", SwingConstants.CENTER);
        slogan.setForeground(Estilo.BRANCO);
        slogan.setFont(Estilo.NORMAL);
        cabecalho.add(logo, BorderLayout.CENTER);
        cabecalho.add(slogan, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Estilo.BRANCO);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 0, 5, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;

        JLabel lblEmail = new JLabel("E-mail");
        lblEmail.setLabelFor(txtEmail);
        lblEmail.setDisplayedMnemonic('E');
        JLabel lblSenha = new JLabel("Senha");
        lblSenha.setLabelFor(txtSenha);
        lblSenha.setDisplayedMnemonic('S');

        g.gridy = 0; form.add(lblEmail, g);
        g.gridy = 1; form.add(txtEmail, g);
        g.gridy = 2; form.add(lblSenha, g);
        g.gridy = 3; form.add(txtSenha, g);

        JButton btnEntrar = Estilo.botao("Entrar");
        btnEntrar.setPreferredSize(new Dimension(260, 36));
        btnEntrar.addActionListener(e -> entrar());
        g.gridy = 4; g.insets = new Insets(15, 0, 5, 0);
        form.add(btnEntrar, g);

        JButton btnCadastrar = new JButton("Não tem conta? Cadastre-se");
        btnCadastrar.setBorderPainted(false);
        btnCadastrar.setContentAreaFilled(false);
        btnCadastrar.setForeground(Estilo.SECUNDARIA);
        btnCadastrar.addActionListener(e -> new TelaCadastroUsuario(this, null).setVisible(true));
        g.gridy = 5; g.insets = new Insets(0, 0, 0, 0);
        form.add(btnCadastrar, g);

        getRootPane().setDefaultButton(btnEntrar);
        getContentPane().add(cabecalho, BorderLayout.NORTH);
        getContentPane().add(form, BorderLayout.CENTER);
    }

    private void entrar() {
        String email = txtEmail.getText().trim();
        String senha = new String(txtSenha.getPassword());
        if (email.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe e-mail e senha.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Usuario u = usuarioDAO.autenticar(email, senha);
            if (u == null) {
                JOptionPane.showMessageDialog(this, "E-mail ou senha incorretos.", "Acesso negado",
                        JOptionPane.ERROR_MESSAGE);
                txtSenha.setText("");
                txtSenha.requestFocus();
                return;
            }
            Sessao.iniciar(u);
            new TelaPrincipal().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao acessar o banco: " + ex.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
