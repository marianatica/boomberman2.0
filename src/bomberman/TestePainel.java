package bomberman;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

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

                janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                janela.add(new PainelJogo(partida));

                janela.pack();

                janela.setLocationRelativeTo(null);

                janela.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}