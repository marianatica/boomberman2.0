package bomberman;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.UUID;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_DICAS = 3;

    private final String nome;
    private final boolean dificil;
    private final long semente;
    private final String[] mapa;
    private Labirinto labirinto;
    private int dicasRestantes;
    private boolean debug;
    private long tempoAtivoNanos;
    private String identificador = UUID.randomUUID().toString();
    private boolean pausada = true;
    private transient long ultimaMedicao;
    private transient boolean executando;
    private transient Thread temporizador;
    private transient String aviso;


    public Partida(String nome, boolean dificil, long semente, String[] mapa) {
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do jogador.");
        }
        this.nome = nome;
        this.dificil = dificil;
        this.semente = semente;
        this.mapa = mapa;
        reiniciar();
    }

    public synchronized void reiniciar() {
        boolean retomar = executando;
        parar();
        tempoAtivoNanos = 0;
        identificador = UUID.randomUUID().toString();
        labirinto = new Labirinto(mapa, semente, dificil, 3);
        dicasRestantes = MAX_DICAS;
        debug = false;
        pausada = true;
        aviso = null;
        if (retomar) { iniciar(); }
    }

    public synchronized String agir(char acao) {
        atualizarRelogio();
        if (executando && pausada) {
            throw new IllegalArgumentException("Continue a partida para jogar.");
        }
        if (terminou()) {
            throw new IllegalArgumentException("A partida já terminou.");
        }
        if (acao == 'I') {
            if (dicasRestantes == 0) {
                throw new IllegalArgumentException("Você já usou as três dicas.");
            }
            dicasRestantes--;
            return labirinto.temPowerUpPerto(3)
                    ? "Há um power-up escondido a até três células."
                    : "Nenhum power-up escondido a até três células.";
        }
        if (acao == 'G') {
            debug = !debug;
            return debug ? "Modo DEBUG ativado." : "Modo DEBUG desativado.";
        }

        if (executando) {
            labirinto.executarAcao(acao, tempoAtivoNanos / 1_000_000);
            verificarDanoJogador();
            concluirSeTerminou();
            return consumirAviso();
        }
        int vidasAnteriores = labirinto.getPersonagem().getVidas();
        labirinto.jogar(acao);
        int vidas = labirinto.getPersonagem().getVidas();
        if (vidas > 0 && vidas < vidasAnteriores) {
            labirinto = new Labirinto(mapa, semente, dificil, vidas);
            return "Você perdeu uma vida. A fase foi reiniciada.";
        }
        return "";
    }

    public synchronized boolean terminou() {
        return labirinto.venceu() || labirinto.getPersonagem().getVidas() == 0;
    }

    public synchronized boolean venceu() {
        return labirinto.venceu();
    }

    public synchronized void exibir() {
        labirinto.exibirMapa(debug);
        Personagem jogador = labirinto.getPersonagem();
        System.out.printf("%s | %s | Vidas: %d | Bombas simultâneas: %d | Raio: %d | Dicas: %d%n",
                nome, dificil ? "Difícil" : "Fácil", jogador.getVidas(),
                jogador.getBombasSimultaneas(), jogador.getAlcanceExplosao(), dicasRestantes);
    }

    public synchronized void salvar(File destino) throws IOException {
        pausar();
        File arquivo = destino.getAbsoluteFile();
        File temporario = File.createTempFile("bomberman-", ".tmp", arquivo.getParentFile());
        try {
            try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(temporario))) {
                saida.writeObject(this);
            }

            // Guarda a versão anterior até terminar a troca do arquivo no Windows.
            File anterior = copiaAnterior(arquivo);
            if (arquivo.exists()) {
                if ((anterior.exists() && !anterior.delete()) || !arquivo.renameTo(anterior)) {
                    throw new IOException("Não foi possível preservar a partida anterior.");
                }
            }
            if (!temporario.renameTo(arquivo)) {
                throw new IOException("Não foi possível substituir o arquivo da partida.");
            }
            anterior.delete();
        } finally {
            temporario.delete();
        }
    }

    public static Partida carregar(File origem) throws IOException {
        File arquivo = origem.exists() ? origem : copiaAnterior(origem);
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof Partida)) {
                throw new IOException("O arquivo não contém uma partida do Bomberman.");
            }
            Partida partida = (Partida) objeto;
            if (partida.labirinto == null || partida.nome == null || partida.mapa == null) {
                throw new IOException("Dados da partida incompletos.");
            }
            partida.pausada = true;
            if (partida.identificador == null) {
                partida.identificador = UUID.randomUUID().toString();
            }
            return partida;
        } catch (ClassNotFoundException e) {
            throw new IOException("O arquivo contém uma classe desconhecida.", e);
        }
    }

    private static File copiaAnterior(File arquivo) {
        return new File(arquivo.getPath() + ".bak");
    }

    static Partida carregarFormatoAnterior(File origem) throws IOException {
        try (BufferedReader entrada = new BufferedReader(new FileReader(origem, StandardCharsets.UTF_8))) {
            if (!"BOMBERMAN-1".equals(entrada.readLine())) {
                throw new IOException("Formato de partida inválido.");
            }
            String nome = entrada.readLine();
            String dificuldade = entrada.readLine();
            String semente = entrada.readLine();
            String acoes = entrada.readLine();
            ArrayList<String> linhas = new ArrayList<>();
            String linha;
            while ((linha = entrada.readLine()) != null) {
                linhas.add(linha);
            }
            if (nome == null || acoes == null || linhas.isEmpty()
                    || (!"F".equals(dificuldade) && !"D".equals(dificuldade))) {
                throw new IOException("Dados da partida antiga incompletos.");
            }

            // Só os arquivos da versão anterior precisam reconstruir a partida pelo histórico.
            Partida partida = new Partida(nome, "D".equals(dificuldade), Long.parseLong(semente),
                    linhas.toArray(new String[0]));
            for (int i = 0; i < acoes.length(); i++) {
                partida.agir(acoes.charAt(i));
            }
            return partida;
        } catch (IllegalArgumentException | MovimentoInvalidoException | LimiteDeBombasAtingidoException e) {
            throw new IOException("Dados da partida antiga inválidos: " + e.getMessage(), e);
        }
    }

    public synchronized Labirinto getLabirinto() {
        return labirinto;
    }

    public String getNome() {
        return nome;
    }

    public boolean isDificil() {
        return dificil;
    }

    public synchronized int getDicasRestantes() {
        return dicasRestantes;
    }

    public synchronized boolean isDebug() {
        return debug;
    }

    public synchronized void iniciar() {
        if (executando || terminou()) {
            return;
        }
        executando = true;
        pausada = false;
        ultimaMedicao = System.nanoTime();
        iniciarRotinasDaFase();
        temporizador = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        Thread.sleep(25);
                        atualizarTempo();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "Bombas-Bomberman");
        temporizador.setDaemon(true);
        temporizador.start();
    }

    private void iniciarRotinasDaFase() {
        labirinto.prepararRelogios(tempoAtivoNanos / 1_000_000);
        for (Inimigo inimigo : labirinto.getInimigos()) {
            inimigo.iniciar(this, labirinto);
        }
    }

    private void atualizarRelogio() {
        long agora = System.nanoTime();
        if (executando && !pausada) {
            tempoAtivoNanos += Math.max(0, agora - ultimaMedicao);
        }
        ultimaMedicao = agora;
    }

    private synchronized void atualizarTempo() {
        if (!executando || Thread.currentThread() != temporizador || pausada) {
            return;
        }
        atualizarRelogio();
        labirinto.atualizarBombas(tempoAtivoNanos / 1_000_000);
        verificarDanoJogador();
        concluirSeTerminou();
    }

    public synchronized void atualizarInimigo(Inimigo inimigo, Labirinto origem) {
        if (!executando || pausada || origem != labirinto || !inimigo.isVivo() || !inimigo.isThreadAtual()) {
            return;
        }
        atualizarRelogio();
        long agora = tempoAtivoNanos / 1_000_000;
        // Atualiza os fusíveis antes de avaliar a metade inicial para sabotagem.
        labirinto.atualizarBombas(agora);
        if (!labirinto.isJogadorAtingido() && inimigo.podeMoverAgora(agora)) {
            labirinto.atualizarMovimentoInimigo(inimigo);
        }
        verificarDanoJogador();
        concluirSeTerminou();
    }

    public synchronized void verificarDanoJogador() {
        if (!labirinto.isJogadorAtingido()) {
            return;
        }
        int vidas = labirinto.getPersonagem().getVidas();
        for (Inimigo inimigo : labirinto.getInimigos()) {
            inimigo.parar();
        }
        if (vidas > 0) {
            labirinto = new Labirinto(mapa, semente, dificil, vidas);
            aviso = "Você perdeu uma vida. A fase foi reiniciada.";
            if (executando) {
                iniciarRotinasDaFase();
            }
        }
    }

    private void concluirSeTerminou() {
        if (terminou()) {
            parar();
        }
    }

    public synchronized void pausar() {
        atualizarRelogio();
        if (executando && !pausada) {
            labirinto.atualizarBombas(tempoAtivoNanos / 1_000_000);
            verificarDanoJogador();
            concluirSeTerminou();
        }
        pausada = true;
    }

    public synchronized void continuar() {
        if (!executando) {
            iniciar();
        } else {
            ultimaMedicao = System.nanoTime();
            pausada = false;
        }
    }

    public synchronized void parar() {
        if (executando) {
            atualizarRelogio();
        }
        executando = false;
        pausada = true;
        if (temporizador != null) {
            temporizador.interrupt();
            temporizador = null;
        }
        if (labirinto != null) {
            for (Inimigo inimigo : labirinto.getInimigos()) {
                inimigo.parar();
            }
        }
    }

    public void iniciarInimigos() { iniciar(); }
    public void pararInimigos() { parar(); }

    public synchronized boolean isPausada() { return pausada; }

    public synchronized long getTempoAtivoMs() {
        atualizarRelogio();
        return tempoAtivoNanos / 1_000_000;
    }

    public String getIdentificador() { return identificador; }

    public synchronized char[][] criarMapaVisual() {
        return labirinto.criarMapaVisual(debug);
    }

    public synchronized String getResumo() {
        Personagem jogador = labirinto.getPersonagem();
        return String.format("%s | %s | Vidas %d | Bombas %d | Alcance %d | Dicas %d | %ds",
                nome, dificil ? "Difícil" : "Fácil", jogador.getVidas(),
                jogador.getBombasSimultaneas(), jogador.getAlcanceExplosao(), dicasRestantes,
                getTempoAtivoMs() / 1000);
    }

    public synchronized String consumirAviso() {
        String resposta = aviso == null ? "" : aviso;
        aviso = null;
        return resposta;
    }

    public synchronized String pedirDica(int linha, int coluna) {
        if (terminou()) {
            throw new IllegalArgumentException("A partida já terminou.");
        }
        if (dicasRestantes == 0) {
            throw new IllegalArgumentException("Você já usou as três dicas.");
        }
        boolean encontrou = labirinto.temPowerUpPerto(linha, coluna, 3);
        dicasRestantes--;
        return encontrou ? "Há um power-up escondido a até três células dessa posição."
                : "Nenhum power-up escondido a até três células dessa posição.";
    }

    public synchronized void alternarDebug() { debug = !debug; }
}
