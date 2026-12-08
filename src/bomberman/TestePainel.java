package bomberman;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class TestePainel {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                Partida partida = new Partida(
                        "Jogador",
                        false,
                        12345L,
                        Labirinto.lerMapa()
                );

                JFrame janela = new JFrame("Bomberman 2.0");

                janela.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        partida.pararInimigos();
                    }
                });

                janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                PainelJogo painel = new PainelJogo(partida);

                janela.add(painel);

                partida.iniciarInimigos();

                janela.pack();

                janela.setLocationRelativeTo(null);

                janela.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}