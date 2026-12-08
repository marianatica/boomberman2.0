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
    private transient boolean executando = false;
    private transient Thread thread;
    private transient Labirinto labirinto;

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

    public void iniciar(Labirinto labirinto) {
        if (executando) {
            return;
        }

        this.labirinto = labirinto;

        executando = true;

        thread = new Thread(this, "Inimigo-" + getX() + "-" + getY());
        thread.start();
    }

    public void parar() {
        executando = false;

        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        while (executando && vivo) {
            try {
                Thread.sleep(INTERVALO_MOVIMENTO_MS);

                if (executando && vivo) {
                    labirinto.atualizarMovimentoInimigo(this);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
