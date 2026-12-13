package Principal;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import Persistencia.SaveDAO;

public class Principal {

    public static void main(String[] args) {
        int usuarioId = 1;
        if (args != null && args.length > 0) {
            try {
                usuarioId = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }
        abrirJogo(usuarioId, true);
    }

    public static void abrirJogo(int usuarioId, boolean fecharSistemaAoSair) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("PokéIF");
            janela.setDefaultCloseOperation(
                fecharSistemaAoSair ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE
            );
            janela.setResizable(false);

            PainelDeJogo jogo = new PainelDeJogo(usuarioId);
            janela.add(jogo);
            janela.pack();
            janela.setLocationRelativeTo(null);

            janela.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    if (jogo.podeSalvarAoFechar()) {
                        SaveDAO.salvarProgresso(jogo.usuarioId, jogo);
                    }
                    jogo.parar();
                }
            });

            janela.setVisible(true);
            jogo.requestFocusInWindow();
            jogo.iniciar();
        });
    }
}