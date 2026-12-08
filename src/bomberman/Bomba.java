package bomberman;

import java.io.IOException;
import java.io.ObjectInputStream;

/** Bomba com fusível contado pelo tempo ativo da partida. */
public class Bomba extends ElementoLabirinto {
    private static final long serialVersionUID = 1L;
    private final int alcance;
    private int tempoRestante = 5;
    private boolean armadilha;
    private long tempoRestanteMs = 5000;
    private long detonacaoEmMs;
    private int versaoTempo = 1;

    public Bomba(int alcance, int x, int y) {
        super(x, y, 'B');
        this.alcance = alcance;
    }

    // Mantém a leitura das ações de partidas antigas, que usavam turnos.
    public boolean atualizarTemporizador() {
        if (!armadilha) {
            tempoRestanteMs = Math.max(0, --tempoRestante * 1000L);
        }
        return !armadilha && tempoRestante == 0;
    }

    public void iniciarTempo(long agoraMs) {
        if (detonacaoEmMs == 0) {
            detonacaoEmMs = agoraMs + tempoRestanteMs;
        }
    }

    public boolean atualizarTempo(long agoraMs) {
        if (armadilha) {
            return false;
        }
        iniciarTempo(agoraMs);
        tempoRestanteMs = Math.max(0, detonacaoEmMs - agoraMs);
        tempoRestante = (int) ((tempoRestanteMs + 999) / 1000);
        return tempoRestanteMs == 0;
    }

    public boolean armarArmadilha() {
        if (armadilha || tempoRestanteMs < 2500) {
            return false;
        }
        armadilha = true;
        simbolo = '#';
        return true;
    }

    public int getAlcance() { return alcance; }
    public boolean isArmadilha() { return armadilha; }
    public long getTempoRestanteMs() { return tempoRestanteMs; }

    private void readObject(ObjectInputStream entrada) throws IOException, ClassNotFoundException {
        entrada.defaultReadObject();
        if (versaoTempo == 0) {
            tempoRestanteMs = Math.max(0, tempoRestante) * 1000L;
            versaoTempo = 1;
        }
    }
}
