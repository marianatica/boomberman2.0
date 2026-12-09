package bomberman;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/** Desenha o tabuleiro usando os sprites do projeto. */
public class PainelJogo extends JPanel {
    private static final int TAMANHO_TILE = 40;
    private final Map<Character, BufferedImage> sprites = new HashMap<>();
    private final Partida partida;

    public PainelJogo(Partida partida) {
        this.partida = partida;
        char[][] mapa = partida.criarMapaVisual();
        setPreferredSize(new Dimension(mapa[0].length * TAMANHO_TILE,
                mapa.length * TAMANHO_TILE));
        setBackground(Color.BLACK);
        carregarSprite('X', "tiles/parede.png");
        carregarSprite('#', "tiles/caixote.png");
        carregarSprite('.', "tiles/chao.png");
        carregarSprite('P', "personagens/jogador.png");
        carregarSprite('C', "personagens/inimigo_regular.png");
        carregarSprite('R', "personagens/inimigo_rastreador.png");
        carregarSprite('S', "personagens/inimigo_sabotador.png");
        carregarSprite('B', "objetos/bomba.png");
        carregarSprite('+', "objetos/fogo.png");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D desenho = (Graphics2D) g.create();
        try {
            char[][] mapa = partida.criarMapaVisual();
            for (int linha = 0; linha < mapa.length; linha++) {
                for (int coluna = 0; coluna < mapa[linha].length; coluna++) {
                    desenharTile(desenho, mapa[linha][coluna],
                            coluna * TAMANHO_TILE, linha * TAMANHO_TILE);
                }
            }
        } finally {
            desenho.dispose();
        }
    }

    private void desenharTile(Graphics2D g, char simbolo, int x, int y) {
        g.drawImage(sprites.get('.'), x, y, TAMANHO_TILE, TAMANHO_TILE, this);
        if (simbolo == '.') {
            return;
        }
        BufferedImage imagem = sprites.get(simbolo);
        if (imagem != null) {
            g.drawImage(imagem, x, y, TAMANHO_TILE, TAMANHO_TILE, this);
            return;
        }
        // Itens e saída usam símbolos enquanto não possuem imagens específicas.
        g.setColor(new Color(25, 31, 39));
        g.fillRoundRect(x + 5, y + 5, 30, 30, 8, 8);
        g.setColor(new Color(255, 220, 100));
        g.setFont(getFont().deriveFont(Font.BOLD, 22f));
        FontMetrics medidas = g.getFontMetrics();
        String texto = String.valueOf(simbolo);
        g.drawString(texto, x + (TAMANHO_TILE - medidas.stringWidth(texto)) / 2,
                y + (TAMANHO_TILE - medidas.getHeight()) / 2 + medidas.getAscent());
    }

    private void carregarSprite(char simbolo, String caminho) {
        URL recurso = getClass().getResource("/bomberman/recursos/" + caminho);
        if (recurso == null) {
            throw new IllegalStateException("Imagem não encontrada: " + caminho);
        }
        try {
            BufferedImage imagem = ImageIO.read(recurso);
            if (imagem == null) {
                throw new IOException("Formato de imagem inválido.");
            }
            sprites.put(simbolo, imagem);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível carregar: " + caminho, e);
        }
    }
}
