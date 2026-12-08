package bomberman;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Mantém as dez vitórias de menor tempo ativo. Empates preservam a ordem de registro. */
public class Ranking {
    private final File arquivo;

    public Ranking(File arquivo) {
        this.arquivo = arquivo;
    }

    public synchronized List<RegistroRanking> carregar() throws IOException {
        File origem = arquivo.isFile() ? arquivo : new File(arquivo.getPath() + ".bak");
        if (!origem.isFile()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(origem))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof List<?>)) {
                throw new IOException("Formato de ranking inválido.");
            }
            List<RegistroRanking> resultados = new ArrayList<>();
            for (Object item : (List<?>) objeto) {
                if (!(item instanceof RegistroRanking)) {
                    throw new IOException("Registro de ranking inválido.");
                }
                RegistroRanking registro = (RegistroRanking) item;
                if (registro.getNome() == null || registro.getIdentificador() == null || registro.getTempoMs() < 0) {
                    throw new IOException("Dados do ranking incompletos.");
                }
                resultados.add(registro);
            }
            ordenar(resultados);
            return resultados;
        } catch (ClassNotFoundException e) {
            throw new IOException("Ranking de uma versão desconhecida.", e);
        }
    }

    public synchronized void registrar(Partida partida) throws IOException {
        if (!partida.venceu()) {
            return;
        }
        List<RegistroRanking> resultados = carregar();
        for (RegistroRanking registro : resultados) {
            if (registro.getIdentificador().equals(partida.getIdentificador())) {
                return;
            }
        }
        resultados.add(new RegistroRanking(partida));
        ordenar(resultados);
        File destino = arquivo.getAbsoluteFile();
        File temporario = File.createTempFile("ranking-", ".tmp", destino.getParentFile());
        File anterior = new File(destino.getPath() + ".bak");
        try {
            try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(temporario))) {
                saida.writeObject(resultados);
            }
            if (destino.exists()
                    && ((anterior.exists() && !anterior.delete()) || !destino.renameTo(anterior))) {
                throw new IOException("Não foi possível preservar o ranking anterior.");
            }
            if (!temporario.renameTo(destino)) {
                throw new IOException("Não foi possível gravar o ranking.");
            }
            anterior.delete();
        } finally {
            temporario.delete();
        }
    }

    private void ordenar(List<RegistroRanking> resultados) {
        resultados.sort(Comparator.comparingLong(RegistroRanking::getTempoMs));
        while (resultados.size() > 10) {
            resultados.remove(resultados.size() - 1);
        }
    }
}
