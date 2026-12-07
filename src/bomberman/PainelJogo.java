package bomberman;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class PainelJogo extends JPanel {

    private static final int TAMANHO_TILE = 48;

    private final Map<Character, BufferedImage> sprites = new HashMap<>();

    private final Partida partida;

    public PainelJogo(Partida partida) {

        this.partida = partida;

        char[][] mapa = partida.getLabirinto()
                .criarMapaVisual(partida.isDebug());

        int largura = mapa[0].length * TAMANHO_TILE;
        int altura = mapa.length * TAMANHO_TILE;

        setPreferredSize(new Dimension(largura, altura));

        setBackground(Color.BLACK);

        carregarSprites();

        setFocusable(true);

        // Atualiza a representação visual a cada 100 ms.
        Timer timer = new Timer(100, e -> repaint());
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        char[][] mapa = partida.getLabirinto()
                .criarMapaVisual(partida.isDebug());

        for (int linha = 0; linha < mapa.length; linha++) {

            for (int coluna = 0; coluna < mapa[linha].length; coluna++) {

                int x = coluna * TAMANHO_TILE;
                int y = linha * TAMANHO_TILE;

                desenharTile(g2, mapa[linha][coluna],x,y);
            }
        }

        g2.dispose();
    }
    private void desenharTile(Graphics2D g, char simbolo,int x,int y) {

        BufferedImage imagem = sprites.get(simbolo);
        char[][] mapa = partida.getLabirinto().criarMapaVisual(partida.isDebug());
        if (imagem != null) {
            for (int i = 0 ; i < mapa.length; i++) {
                for (int j = 0; j < mapa[j].length; j++) {
                    g.drawImage(
                            sprites.get('.'),
                            j * TAMANHO_TILE,
                            i * TAMANHO_TILE,
                            TAMANHO_TILE,
                            TAMANHO_TILE,
                            this
                    );
                }
            }
            g.drawImage(
                    imagem,
                    x,
                    y,
                    TAMANHO_TILE,
                    TAMANHO_TILE,
                    this
            );
        }
    }
    private void carregarSprites() {

        try {
            sprites.put('X', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/tiles/parede.png")));

            sprites.put('#', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/tiles/caixote.png")));

            sprites.put('.', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/tiles/chao.png")));

            sprites.put('P', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/personagens/jogador.png")));
            sprites.put('C', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/personagens/inimigo_regular.png")));

            sprites.put('R', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/personagens/inimigo_rastreador.png")));

            sprites.put('S', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/personagens/inimigo_sabotador.png")));

        } catch (IOException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao carregar sprites!", e);
        }
    }
}