package bomberman;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class TelaRanking extends JDialog {
    public TelaRanking(JFrame inicio) throws IOException {
        super(inicio, "Ranking — dez melhores tempos", true);
        List<RegistroRanking> registros = new Ranking(new File("ranking-bomberman.dat")).carregar();
        String[][] dados = new String[registros.size()][4];
        for (int i = 0; i < registros.size(); i++) {
            RegistroRanking registro = registros.get(i);
            dados[i][0] = String.valueOf(i + 1);
            dados[i][1] = registro.getNome();
            dados[i][2] = registro.isDificil() ? "Difícil" : "Fácil";
            dados[i][3] = String.format("%.2f s", registro.getTempoMs() / 1000.0);
        }
        JTable tabela = new JTable(dados, new String[]{"Posição", "Jogador", "Dificuldade", "Tempo ativo"}) {
            @Override
            public boolean isCellEditable(int linha, int coluna) { return false; }
        };
        tabela.setRowHeight(28);
        tabela.getTableHeader().setReorderingAllowed(false);
        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        conteudo.add(new JLabel(registros.isEmpty() ? "Ainda não há vitórias registradas."
                : "Vitórias ordenadas pelo menor tempo de jogo, descontando pausas."), BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JButton fechar = new JButton("Voltar");
        fechar.addActionListener(e -> dispose());
        conteudo.add(fechar, BorderLayout.SOUTH);
        setContentPane(conteudo);
        setSize(580, 410);
        setLocationRelativeTo(inicio);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}
