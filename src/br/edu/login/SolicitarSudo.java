package br.edu.login;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;

/** Auxiliar local sudo -A: stdout é reservado à resposta pedida pelo sudo. */
public final class SolicitarSudo {
    private SolicitarSudo() {}

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) System.exit(1);
        var resposta = new AtomicReference<char[]>();
        try {
            SwingUtilities.invokeAndWait(() -> resposta.set(abrirJanela()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.exit(1);
        } catch (java.lang.reflect.InvocationTargetException e) {
            System.err.println("Não foi possível abrir a janela de autorização do Prosa Code.");
            System.exit(1);
        }
        char[] senha = resposta.getAndSet(null);
        if (senha == null) System.exit(1);
        if (senha.length == 0) System.exit(1);
        boolean enviada;
        try {
            var saida = new OutputStreamWriter(System.out);
            saida.write(senha);
            saida.write('\n');
            saida.flush();
            enviada = !System.out.checkError();
        } catch (IOException e) {
            enviada = false;
        } finally {
            Arrays.fill(senha, '\0');
        }
        if (!enviada) System.exit(1);
    }

    private static char[] abrirJanela() {
        String autorizar = "Autorizar sudo";
        String cancelar = "Cancelar";
        var texto = new JLabel("Senha do usuário Linux para preparar o MySQL local:");
        texto.setForeground(new Color(0x301c2a));
        var campo = new JPasswordField(24);
        campo.getAccessibleContext().setAccessibleName("Senha do sudo");
        texto.setLabelFor(campo);
        var conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBackground(new Color(0xe6efc2));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        conteudo.add(texto, BorderLayout.NORTH);
        conteudo.add(campo, BorderLayout.CENTER);
        var opcoes = new JOptionPane(conteudo, JOptionPane.QUESTION_MESSAGE, JOptionPane.DEFAULT_OPTION,
                null, new Object[]{autorizar, cancelar}, cancelar);
        JDialog janela = opcoes.createDialog(null, "Prosa Code — Autorização do sudo");
        janela.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        janela.setAlwaysOnTop(true);
        campo.addActionListener(e -> opcoes.setValue(autorizar));
        try {
            SwingUtilities.invokeLater(campo::requestFocusInWindow);
            janela.setVisible(true);
            return autorizar.equals(opcoes.getValue()) ? campo.getPassword() : null;
        } finally {
            campo.setText("");
            janela.dispose();
        }
    }
}
