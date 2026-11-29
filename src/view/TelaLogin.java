package view;

import util.Autenticacao;
import util.LogConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Diálogo modal de login por senha simples. Exibido antes da tela principal.
 */
public class TelaLogin extends JDialog {

    private final JPasswordField campoSenha = new JPasswordField(18);
    private final JLabel lblErro = new JLabel(" ");
    private boolean autenticado = false;

    public TelaLogin() {
        super((Frame) null, "Login - Sistema de Projetos", true);

        JPanel painel = new JPanel(new GridLayout(0, 1, 0, 8));
        painel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titulo = new JLabel("Sistema de Projetos");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        painel.add(titulo);
        painel.add(new JLabel("Digite a senha para acessar:"));
        painel.add(campoSenha);

        lblErro.setForeground(Color.decode("#ad4335"));
        painel.add(lblErro);

        JButton btnEntrar = new JButton("Entrar");
        JButton btnSair = new JButton("Sair");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.add(btnSair);
        botoes.add(btnEntrar);
        painel.add(botoes);

        btnEntrar.addActionListener(e -> tentarEntrar());
        campoSenha.addActionListener(e -> tentarEntrar());
        btnSair.addActionListener(e -> dispose());

        setContentPane(painel);
        getRootPane().setDefaultButton(btnEntrar);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void tentarEntrar() {
        String senha = new String(campoSenha.getPassword());
        if (Autenticacao.validar(senha)) {
            autenticado = true;
            LogConfig.access("Login realizado com sucesso na interface Swing.");
            dispose();
        } else {
            LogConfig.access("Tentativa de login com senha incorreta na interface Swing.");
            lblErro.setText("Senha incorreta.");
            campoSenha.setText("");
            campoSenha.requestFocusInWindow();
        }
    }

    /** Exibe o diálogo (bloqueante) e retorna true se a senha estava correta. */
    public boolean exibir() {
        setVisible(true);
        return autenticado;
    }
}
