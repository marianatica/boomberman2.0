package bomberman;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Mariana e Luiz
 */
public abstract class Inimigo extends ElementoLabirinto implements IDestrutivel, Runnable{
    private static final long serialVersionUID = 1L;
    private final int intervalo;
    private volatile boolean vivo = true;

    private static final int INTERVALO_MOVIMENTO_MS = 500;
    private transient volatile boolean executando;
    private transient volatile Thread thread;
    private transient Partida partida;
    private transient Labirinto labirinto;
    private long proximoMovimentoMs;

    protected Inimigo(int intervalo, int x, int y, char simbolo) {
        super(x, y, simbolo);
        this.intervalo = intervalo;
    }

    public boolean podeAgir(int turno) {
        return vivo && turno % intervalo == 0;
    }

    public abstract void mover(Personagem personagem, Labirinto labirinto);

    protected void moverAleatoriamente(Labirinto labirinto) {
        List<int[]> livres = new ArrayList<>();
        for (int[] direcao : Labirinto.DIRECOES) {
            if (labirinto.inimigoPodeEntrar(x + direcao[0], y + direcao[1])) {
                livres.add(direcao);
            }
        }
        if (!livres.isEmpty()) {
            int[] direcao = livres.get(labirinto.sortear(livres.size()));
            x += direcao[0];
            y += direcao[1];
        }
    }

    @Override
    public void receberExplosao() {
        vivo = false;
    }

    public boolean isVivo() {
        return vivo;
    }

    public void iniciar(Partida partida, Labirinto labirinto) {
        if (executando) {
            return;
        }
        this.partida = partida;
        this.labirinto = labirinto;
        executando = true;
        thread = new Thread(this, "Inimigo-" + simbolo + "-" + x + "-" + y);
        thread.setDaemon(true);
        thread.start();
    }

    public void prepararTempo(long agoraMs) {
        if (proximoMovimentoMs == 0) {
            proximoMovimentoMs = agoraMs + INTERVALO_MOVIMENTO_MS * intervalo;
        }
    }

    public boolean podeMoverAgora(long agoraMs) {
        prepararTempo(agoraMs);
        if (agoraMs < proximoMovimentoMs) {
            return false;
        }
        proximoMovimentoMs = agoraMs + INTERVALO_MOVIMENTO_MS * intervalo;
        return vivo;
    }

    public boolean isThreadAtual() {
        return executando && Thread.currentThread() == thread;
    }

    public void parar() {
        executando = false;
        Thread atual = thread;
        if (atual != null) {
            atual.interrupt();
        }
    }

    @Override
    public void run() {
        Thread atual = Thread.currentThread();
        while (executando && vivo && atual == thread) {
            try {
                Thread.sleep(40);
                partida.atualizarInimigo(this, labirinto);
            } catch (InterruptedException e) {
                atual.interrupt();
                break;
            }
        }
    }
}
