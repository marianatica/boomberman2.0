package bomberman;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Recebe as opções de uma partida nova ou recupera a partida salva. */
public class TelaConfiguracao extends JDialog {
    private final JFrame inicio;
    private final JTextField nome = new JTextField(24);
    private final JComboBox<String> dificuldade = new JComboBox<>(new String[]{"Fácil", "Difícil"});

    public TelaConfiguracao(JFrame inicio) {
        super(inicio, "Preparar partida", true);
        this.inicio = inicio;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 8));
        campos.add(new JLabel("Nome do jogador"));
        campos.add(nome);
        campos.add(new JLabel("Dificuldade"));
        campos.add(dificuldade);

        JButton jogar = new JButton("Iniciar jogo");
        jogar.addActionListener(e -> iniciarJogo());
        JButton carregar = new JButton("Carregar jogo salvo");
        carregar.addActionListener(e -> carregarJogo());
        JButton voltar = new JButton("Voltar");
        voltar.addActionListener(e -> dispose());
        JPanel botoes = new JPanel(new GridLayout(0, 1, 0, 8));
        botoes.add(jogar);
        botoes.add(carregar);
        botoes.add(voltar);

        JPanel conteudo = new JPanel(new BorderLayout(0, 20));
        conteudo.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        conteudo.add(campos, BorderLayout.CENTER);
        conteudo.add(botoes, BorderLayout.SOUTH);
        setContentPane(conteudo);
        getRootPane().setDefaultButton(jogar);
        pack();
        setResizable(false);
        setLocationRelativeTo(inicio);
    }

    private void iniciarJogo() {
        String nomeJogador = nome.getText().trim();
        if (nomeJogador.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do jogador.",
                    "Nome obrigatório", JOptionPane.WARNING_MESSAGE);
            nome.requestFocusInWindow();
            return;
        }
        try {
            Partida partida = new Partida(nomeJogador, dificuldade.getSelectedIndex() == 1,
                    new Random().nextLong(), Labirinto.lerMapa());
            abrirPartida(partida, false);
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            mostrarErro(e);
        }
    }

    private void carregarJogo() {
        try {
            Partida partida;
            try {
                partida = Partida.carregar(new File("partida-bomberman.dat"));
            } catch (FileNotFoundException e) {
                File antigo = new File("partida-bomberman.txt");
                if (!antigo.isFile()) {
                    throw e;
                }
                partida = Partida.carregarFormatoAnterior(antigo);
            }
            abrirPartida(partida, true);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Nenhuma partida salva encontrada.",
                    "Carregar jogo", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            mostrarErro(e);
        }
    }

    private void abrirPartida(Partida partida, boolean carregada) {
        TelaJogo jogo = new TelaJogo(inicio, partida, carregada);
        dispose();
        inicio.setVisible(false);
        jogo.setVisible(true);
    }

    private void mostrarErro(Exception erro) {
        JOptionPane.showMessageDialog(this, "Não foi possível abrir a partida.\n" + erro.getMessage(),
                "Erro ao iniciar", JOptionPane.ERROR_MESSAGE);
    }
}
