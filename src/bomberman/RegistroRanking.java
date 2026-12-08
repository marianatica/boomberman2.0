package bomberman;

import java.io.Serializable;

/** Resultado de uma vitória, identificado pela partida para evitar duplicação. */
public class RegistroRanking implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String identificador;
    private final String nome;
    private final boolean dificil;
    private final long tempoMs;

    public RegistroRanking(Partida partida) {
        identificador = partida.getIdentificador();
        nome = partida.getNome();
        dificil = partida.isDificil();
        tempoMs = partida.getTempoAtivoMs();
    }

    public String getIdentificador() { return identificador; }
    public String getNome() { return nome; }
    public boolean isDificil() { return dificil; }
    public long getTempoMs() { return tempoMs; }
}
