package bomberman;

import javax.swing.*;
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
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class PainelJogo extends JPanel {

    private static final int TAMANHO_TILE = 48;
    private final Map<Character, BufferedImage> sprites = new HashMap<>();
    private final Partida partida;
    private char direcaoAtual = '\0';
    private Timer timerMovimento;
    private boolean jogoEncerrado = false;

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

        configurarControles();

        timerMovimento = new Timer(120,e -> moverJogador());
        timerMovimento.start();


        // Atualiza a representação visual a cada 100 ms.
        Timer timer = new Timer(100, e -> atualizarJogo());
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        char[][] mapa = partida.getLabirinto()
                .criarMapaVisual(partida.isDebug());

        // 1. Desenha o chão em todas as posições
        for (int linha = 0; linha < mapa.length; linha++) {
            for (int coluna = 0; coluna < mapa[linha].length; coluna++) {

                int x = coluna * TAMANHO_TILE;
                int y = linha * TAMANHO_TILE;

                g2.drawImage(
                        sprites.get('.'),
                        x, y,
                        TAMANHO_TILE,
                        TAMANHO_TILE,
                        this
                );
            }
        }

        // 2. Desenha os elementos por cima do chão
        for (int linha = 0; linha < mapa.length; linha++) {
            for (int coluna = 0; coluna < mapa[linha].length; coluna++) {

                int x = coluna * TAMANHO_TILE;
                int y = linha * TAMANHO_TILE;

                if (mapa[linha][coluna] != '.') {
                    desenharTile(g2, mapa[linha][coluna], x, y);
                }
            }
        }

        g2.dispose();
    }
    private void atualizarJogo() {
        if (jogoEncerrado) {
            return;
        }

        partida.verificarDanoJogador();

        boolean terminou;
        boolean venceu;

        synchronized (partida.getLabirinto()) {
            terminou = partida.terminou();
            venceu = partida.venceu();
        }

        if (terminou) {
            jogoEncerrado = true;
            partida.pararInimigos();

            repaint();

            JOptionPane.showMessageDialog(
                    this,
                    venceu ? "Você venceu!" : "Game Over!"
            );

            return;
        }

        repaint();
    }
    private void desenharTile(Graphics2D g, char simbolo, int x, int y) {

        BufferedImage imagem = sprites.get(simbolo);

        if (imagem != null) {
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

            sprites.put('+', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/objetos/fogo.png")));

            sprites.put('B', ImageIO.read(
                    getClass().getResource("/bomberman/recursos/objetos/bomba.png")));
        } catch (IOException | IllegalArgumentException e) {
            throw new RuntimeException("Erro ao carregar sprites!", e);
        }
    }
    private void configurarControles(){
        registrarTecla(KeyEvent.VK_W, 'W');
        registrarTecla(KeyEvent.VK_UP, 'W');

        registrarTecla(KeyEvent.VK_S, 'S');
        registrarTecla(KeyEvent.VK_DOWN, 'S');

        registrarTecla(KeyEvent.VK_A, 'A');
        registrarTecla(KeyEvent.VK_LEFT, 'A');

        registrarTecla(KeyEvent.VK_D, 'D');
        registrarTecla(KeyEvent.VK_RIGHT, 'D');
    }
    private void registrarTecla (int tecla, char direcao){
        String nomePressionada = "pressionada_"+ tecla;
        String nomeSolta = "solta_"+ tecla;

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tecla, 0, false),nomePressionada);

        getActionMap().put(nomePressionada, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                direcaoAtual = direcao;
            }
        });
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tecla, 0, true), nomeSolta);

        getActionMap().put(nomeSolta, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (direcaoAtual == direcao) {
                    direcaoAtual = '\0';
                }
            }
        });
    }
    private void moverJogador() {
        if (jogoEncerrado) {
            return;
        }
        if (direcaoAtual == '\0') {
            return;
        }

        Labirinto labirinto = partida.getLabirinto();

        try {
            labirinto.movimentarJogador(direcaoAtual);
        } catch (MovimentoInvalidoException e) {
            // O personagem não pode avançar nessa direção.
        }

        repaint();
    }
}