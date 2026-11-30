package br.com.finanplane;

import br.com.finanplane.conexao.Conexao;
import br.com.finanplane.view.TelaLogin;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * FinanPlane - Sistema desktop de controle financeiro e previsão de gastos.
 * Projeto Integrador Senac - Etapa 4 (integração com banco de dados MySQL).
 *
 * @author Thayná Souza de Melo
 */
public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // mantém o visual padrão do Java
        }

        SwingUtilities.invokeLater(() -> {
            if (!Conexao.testar()) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível conectar ao banco de dados MySQL.\n\n"
                        + "Verifique se:\n"
                        + " • o MySQL está em execução;\n"
                        + " • o script database/finanplane.sql foi executado no Workbench;\n"
                        + " • usuário e senha estão corretos em src/main/resources/db.properties.",
                        "FinanPlane - Erro de conexão", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            new TelaLogin().setVisible(true);
        });
    }
}
