package app;

import view.TelaPrincipal;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se falhar, utiliza a aparência padrão do Swing.
        }
        // Inicia a interface na thread de eventos do Swing.
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    TelaPrincipal tela = new TelaPrincipal();
                    tela.setVisible(true);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Não foi possível conectar ao MySQL.\n" + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
