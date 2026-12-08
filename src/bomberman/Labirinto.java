package bomberman;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * @author Mariana e Luiz
 */
public class Labirinto implements Serializable {
    private static final long serialVersionUID = 1L;
    static final int[][] DIRECOES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final ElementoLabirinto[][] matriz;
    private final boolean[][] fogo;
    private long[][] fogoAteMs;
    private long tempoAtualMs;
    private final List<Bomba> bombas = new ArrayList<>();
    private final Random random;
    private int turno;
    private boolean jogadorAtingido;
    private final List<Inimigo> inimigos = new ArrayList<>();
    private final Personagem personagem;

    public Labirinto(String[] mapa, long semente, boolean dificil, int vidas) {
        int tamanho = mapa.length;
        matriz = new ElementoLabirinto[tamanho][tamanho];
        fogo = new boolean[tamanho][tamanho];
        fogoAteMs = new long[tamanho][tamanho];
        random = new Random(semente);
        List<int[]> livres = new ArrayList<>();
        Personagem jogador = null;
        for (int x = 0; x < tamanho; x++) {
            if (mapa[x].length() != tamanho) {
                throw new IllegalArgumentException("O mapa deve ser quadrado.");
            }
            for (int y = 0; y < tamanho; y++) {
                switch (mapa[x].charAt(y)) {
                    case 'X':
                        matriz[x][y] = new Parede(x, y);
                        break;
                    case 'P':
                        if (jogador != null) {
                            throw new IllegalArgumentException("O mapa deve ter um único jogador.");
                        }
                        jogador = new Personagem(vidas, 1, 1, x, y);
                        break;
                    case '.':
                        livres.add(new int[]{x, y});
                        break;
                    default:
                        throw new IllegalArgumentException("Símbolo desconhecido no mapa.");
                }
            }
        }
        if (jogador == null) {
            throw new IllegalArgumentException("Posição inicial do jogador ausente.");
        }
        personagem = jogador;
        for (int i = livres.size() - 1; i >= 0; i--) {
            int[] celula = livres.get(i);
            if (distanciaDoJogador(celula[0], celula[1]) <= 2) {
                livres.remove(i);
            }
        }
        int quantidadeInimigos = dificil ? 4 : 2;
        int quantidadeCaixotes = 18;
        if (livres.size() < quantidadeCaixotes + quantidadeInimigos) {
            throw new IllegalArgumentException("O mapa tem poucas células livres.");
        }
        Collections.shuffle(livres, random);
        for (int i = 0; i < quantidadeCaixotes; i++) {
            int[] celula = livres.get(i);
            int x = celula[0];
            int y = celula[1];
            ElementoLabirinto conteudo = null;
            switch (i) {
                case 0:
                    conteudo = new PortaSaida(x, y);
                    break;
                case 1:
                case 2:
                    conteudo = new AumentoAlcance(x, y);
                    break;
                case 3:
                case 4:
                    conteudo = new AumentoBombas(x, y);
                    break;
                default:
                    break;
            }
            matriz[x][y] = new Caixote(conteudo, x, y);
        }
        int[] comum = livres.get(quantidadeCaixotes);
        int[] rastreador = livres.get(quantidadeCaixotes + 1);
        inimigos.add(new InimigoRegular(2, comum[0], comum[1]));
        inimigos.add(new InimigoRastreador(1, rastreador[0], rastreador[1]));
        if (dificil) {
            int[] sabotador = livres.get(quantidadeCaixotes + 2);
            int[] outro = livres.get(quantidadeCaixotes + 3);
            inimigos.add(new InimigoSabotador(1, sabotador[0], sabotador[1]));
            inimigos.add(new InimigoRegular(2, outro[0], outro[1]));
        }
    }

    public static String[] lerMapa() throws IOException {
        InputStream arquivo = Labirinto.class.getResourceAsStream("mapa.txt");
        if (arquivo == null) {
            throw new IOException("Arquivo mapa.txt não encontrado.");
        }
        List<String> linhas = new ArrayList<>();
        try (Scanner leitor = new Scanner(arquivo, StandardCharsets.UTF_8.name())) {
            while (leitor.hasNextLine()) {
                linhas.add(leitor.nextLine());
            }
            if (leitor.ioException() != null) {
                throw leitor.ioException();
            }
        }
        return linhas.toArray(new String[0]);
    }

    public boolean dentroDoMapa(int x, int y) {
        return x >= 0 && x < matriz.length && y >= 0 && y < matriz.length;
    }

    public boolean posicaoLivre(int x, int y) {
        if (!dentroDoMapa(x, y) || matriz[x][y] instanceof Parede || matriz[x][y] instanceof Caixote) {
            return false;
        }
        Bomba bomba = bombaEm(x, y);
        return bomba == null || bomba.isArmadilha();
    }

    boolean inimigoPodeEntrar(int x, int y) {
        return posicaoLivre(x, y) && bombaEm(x, y) == null && inimigoEm(x, y) == null;
    }

    int sortear(int limite) {
        return random.nextInt(limite);
    }

    Bomba bombaEm(int x, int y) {
        for (Bomba bomba : bombas) {
            if (bomba.getX() == x && bomba.getY() == y) {
                return bomba;
            }
        }
        return null;
    }

    public void jogar(char acao) {
        Bomba nova = null;
        switch (acao) {
            case 'W':
            case 'A':
            case 'S':
            case 'D':
                personagem.mover(acao, this);
                break;
            case 'B':
                nova = plantarBomba();
                break;
            case 'T':
                break; // Esperar.
            default:
                throw new IllegalArgumentException("Comando inválido.");
        }

        for (boolean[] linha : fogo) {
            Arrays.fill(linha, false);
        }
        turno++;
        jogadorAtingido = false;
        int x = personagem.getX();
        int y = personagem.getY();
        Bomba armadilha = bombaEm(x, y);
        if (armadilha != null && armadilha.isArmadilha()) {
            detonar(armadilha);
        }
        if (inimigoEm(x, y) != null) {
            causarDanoAoJogador();
        }
        if (matriz[x][y] instanceof PowerUp) {
            PowerUp item = (PowerUp) matriz[x][y];
            item.aplicar(personagem);
            matriz[x][y] = null;
        }

        for (Inimigo inimigo : inimigos) {
            if (inimigo.podeAgir(turno)) {
                inimigo.mover(personagem, this);
                if (inimigo.getX() == x && inimigo.getY() == y) {
                    causarDanoAoJogador();
                }
            }
        }
        for (Bomba bomba : new ArrayList<>(bombas)) {
            if (bomba != nova && bombas.contains(bomba) && bomba.atualizarTemporizador()) {
                detonar(bomba);
            }
        }
        for (int i = inimigos.size() - 1; i >= 0; i--) {
            if (!inimigos.get(i).isVivo()) {
                inimigos.remove(i);
            }
        }
    }

    private Bomba plantarBomba() {
        int ativas = 0;
        for (Bomba bomba : bombas) {
            if (!bomba.isArmadilha()) {
                ativas++;
            }
        }
        if (ativas >= personagem.getBombasSimultaneas()) {
            throw new LimiteDeBombasAtingidoException();
        }
        if (bombaEm(personagem.getX(), personagem.getY()) != null) {
            throw new IllegalArgumentException("Já há uma bomba nesta célula.");
        }
        Bomba bomba = personagem.gerarBomba();
        bombas.add(bomba);
        return bomba;
    }

    private void detonar(Bomba bomba) {
        bombas.remove(bomba);
        new Explosao().propagar(bomba, this);
    }

    boolean atingirCelula(int x, int y) {
        if (!dentroDoMapa(x, y) || matriz[x][y] instanceof Parede) {
            return false;
        }
        fogo[x][y] = true;
        prepararFogo();
        fogoAteMs[x][y] = tempoAtualMs + 650;

        if (matriz[x][y] instanceof Caixote) {
            Caixote caixote = (Caixote) matriz[x][y];
            caixote.receberExplosao();
            if (caixote.isDestruido()) {
                matriz[x][y] = caixote.revelarConteudo();
            }
            return false;
        }
        Inimigo inimigo = inimigoEm(x, y);
        if (inimigo != null) {
            inimigo.receberExplosao();
        }
        if (personagem.getX() == x && personagem.getY() == y) {
            causarDanoAoJogador();
        }
        Bomba outra = bombaEm(x, y);
        if (outra != null) {
            detonar(outra);
            return !outra.isArmadilha();
        }
        return true;
    }

    private void causarDanoAoJogador() {
        if (!jogadorAtingido) {
            personagem.receberExplosao();
            jogadorAtingido = true;
        }
    }

    public boolean venceu() {
        return !jogadorAtingido && inimigos.isEmpty()
                && matriz[personagem.getX()][personagem.getY()] instanceof PortaSaida;
    }

    public Inimigo inimigoEm(int x, int y) {
        for (Inimigo inimigo : inimigos) {
            if (inimigo.isVivo() && inimigo.getX() == x && inimigo.getY() == y) {
                return inimigo;
            }
        }
        return null;
    }

    private int distanciaDoJogador(int x, int y) {
        return Math.abs(personagem.getX() - x) + Math.abs(personagem.getY() - y);
    }

    public boolean temPowerUpPerto(int distancia) {
        for (int x = 0; x < matriz.length; x++) {
            for (int y = 0; y < matriz.length; y++) {
                if (distanciaDoJogador(x, y) <= distancia
                        && matriz[x][y] instanceof Caixote
                        && ((Caixote) matriz[x][y]).revelarConteudo() instanceof PowerUp) {
                    return true;
                }
            }
        }
        return false;
    }

    public void exibirMapa(boolean debug) {
        for (int x = 0; x < matriz.length; x++) {
            for (int y = 0; y < matriz.length; y++) {
                Inimigo inimigo = inimigoEm(x, y);
                Bomba bomba = bombaEm(x, y);
                if (fogo[x][y]) {
                    System.out.print("+ ");
                } else if (personagem.getX() == x && personagem.getY() == y) {
                    System.out.print("P ");
                } else if (bomba != null) {
                    System.out.print(bomba.getSimbolo() + " ");
                } else if (inimigo != null) {
                    System.out.print(inimigo.getSimbolo() + " ");
                } else {
                    ElementoLabirinto elemento = matriz[x][y];
                    if (debug && elemento instanceof Caixote) {
                        ElementoLabirinto conteudo = ((Caixote) elemento).revelarConteudo();
                        if (conteudo != null) {
                            elemento = conteudo;
                        }
                    }
                    System.out.print(elemento == null ? ". " : elemento.getSimbolo() + " ");
                }
            }
            System.out.println();
        }
    }

    public Personagem getPersonagem() {
        return personagem;
    }
    public synchronized char[][] criarMapaVisual(boolean debug) {

        char[][] mapaVisual = new char[matriz.length][matriz[0].length];

        for (int x = 0; x < matriz.length; x++) {

            for (int y = 0; y < matriz[x].length; y++) {

                Inimigo inimigo = inimigoEm(x, y);
                Bomba bomba = bombaEm(x, y);

                if (fogo[x][y]) {
                    mapaVisual[x][y] = '+';

                } else if (personagem.getX() == x
                        && personagem.getY() == y) {

                    mapaVisual[x][y] = 'P';

                } else if (bomba != null) {

                    mapaVisual[x][y] = bomba.getSimbolo();

                } else if (inimigo != null) {

                    mapaVisual[x][y] = inimigo.getSimbolo();

                } else {

                    ElementoLabirinto elemento = matriz[x][y];

                    if (debug && elemento instanceof Caixote) {

                        ElementoLabirinto conteudo =
                                ((Caixote) elemento).revelarConteudo();

                        if (conteudo != null) {
                            elemento = conteudo;
                        }
                    }

                    mapaVisual[x][y] = elemento == null
                            ? '.'
                            : elemento.getSimbolo();
                }
            }
        }

        return mapaVisual;
    }
    public synchronized void atualizarMovimentoInimigo(Inimigo inimigo) {
        if (!inimigo.isVivo() || jogadorAtingido) {
            return;
        }

        inimigo.mover(personagem, this);
        if (fogo[inimigo.getX()][inimigo.getY()]) {
            inimigo.receberExplosao();
            inimigo.parar();
        }

        if (inimigo.isVivo() && inimigo.getX() == personagem.getX()
                && inimigo.getY() == personagem.getY()) {
            causarDanoAoJogador();
        }
    }
    public List<Inimigo> getInimigos() {
        return new ArrayList<>(inimigos);
    }
    public synchronized void movimentarJogador(char direcao)
            throws MovimentoInvalidoException {
        if (jogadorAtingido) {
            return;
        }
                personagem.mover(direcao, this);

                Inimigo inimigo = inimigoEm(
                personagem.getX(),
                personagem.getY()
            );

                if (inimigo != null && inimigo.isVivo()) {
                    causarDanoAoJogador();
                }
            }
    public synchronized boolean isJogadorAtingido(){
        return jogadorAtingido;
    }

    private void prepararFogo() {
        if (fogoAteMs == null) {
            fogoAteMs = new long[matriz.length][matriz.length];
        }
    }

    public void executarAcao(char acao, long agoraMs) {
        tempoAtualMs = agoraMs;
        if (jogadorAtingido) {
            return;
        }
        if (acao == 'B') {
            plantarBomba().iniciarTempo(agoraMs);
        } else if (acao == 'W' || acao == 'A' || acao == 'S' || acao == 'D') {
            movimentarJogador(acao);
        } else {
            throw new IllegalArgumentException("Comando inválido.");
        }
        verificarCelulaJogador();
    }

    private void verificarCelulaJogador() {
        int x = personagem.getX();
        int y = personagem.getY();
        Bomba bomba = bombaEm(x, y);
        if (bomba != null && bomba.isArmadilha()) {
            detonar(bomba);
        }
        if (fogo[x][y] || inimigoEm(x, y) != null) {
            causarDanoAoJogador();
        }
        if (!jogadorAtingido && matriz[x][y] instanceof PowerUp) {
            ((PowerUp) matriz[x][y]).aplicar(personagem);
            matriz[x][y] = null;
        }
    }

    public void prepararRelogios(long agoraMs) {
        tempoAtualMs = agoraMs;
        for (Bomba bomba : bombas) {
            bomba.iniciarTempo(agoraMs);
        }
        for (Inimigo inimigo : inimigos) {
            inimigo.prepararTempo(agoraMs);
        }
    }

    public void atualizarBombas(long agoraMs) {
        tempoAtualMs = agoraMs;
        prepararFogo();
        for (int x = 0; x < matriz.length; x++) {
            for (int y = 0; y < matriz.length; y++) {
                if (fogo[x][y] && agoraMs >= fogoAteMs[x][y]) {
                    fogo[x][y] = false;
                }
            }
        }
        for (Bomba bomba : new ArrayList<>(bombas)) {
            if (bombas.contains(bomba) && bomba.atualizarTempo(agoraMs)) {
                detonar(bomba);
            }
        }
        for (int i = inimigos.size() - 1; i >= 0; i--) {
            if (!inimigos.get(i).isVivo()) {
                inimigos.get(i).parar();
                inimigos.remove(i);
            }
        }
        verificarCelulaJogador();
    }

    public boolean temPowerUpPerto(int linha, int coluna, int distancia) {
        if (!dentroDoMapa(linha, coluna)) {
            throw new IllegalArgumentException("A posição deve estar dentro do mapa.");
        }
        for (int x = 0; x < matriz.length; x++) {
            for (int y = 0; y < matriz.length; y++) {
                if (Math.abs(x - linha) + Math.abs(y - coluna) <= distancia
                        && matriz[x][y] instanceof Caixote
                        && ((Caixote) matriz[x][y]).revelarConteudo() instanceof PowerUp) {
                    return true;
                }
            }
        }
        return false;
    }
}
