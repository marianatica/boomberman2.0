package bomberman;

import javax.swing.SwingUtilities;

/** Atalho para conferir o jogo com um cenário reproduzível. */
public class TestePainel {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                TelaInicial inicio = new TelaInicial();
                Partida partida = new Partida("Jogador", false, 12345L, Labirinto.lerMapa());
                new TelaJogo(inicio, partida).setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
