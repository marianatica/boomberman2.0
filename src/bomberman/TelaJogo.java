package bomberman;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;

/** Apresenta e controla a versão gráfica da partida por turnos. */
public class TelaJogo extends JFrame {
    private final JFrame inicio;
    private final Partida partida;
    private final PainelJogo painel;
    private final JLabel atributos = new JLabel();
    private final JLabel mensagem = new JLabel("Mova com W/A/S/D. Plante com B e espere com T.");
    private final JButton debug = new JButton("DEBUG");

    public TelaJogo(JFrame inicio, Partida partida) {
        super("Bomberman 2.0 — " + partida.getNome());
        this.inicio = inicio;
        this.partida = partida;
        painel = new PainelJogo(partida);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sair();
            }
        });

        JPanel cabecalho = new JPanel(new BorderLayout(0, 6));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        cabecalho.add(atributos, BorderLayout.NORTH);
        cabecalho.add(new JLabel("Partida por turnos"), BorderLayout.SOUTH);
        add(cabecalho, BorderLayout.NORTH);
        JScrollPane tabuleiro = new JScrollPane(painel);
        tabuleiro.setPreferredSize(new java.awt.Dimension(524, 524));
        add(tabuleiro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        JButton bomba = new JButton("Bomba (B)");
        bomba.addActionListener(e -> agir('B'));
        JButton esperar = new JButton("Esperar (T)");
        esperar.addActionListener(e -> agir('T'));
        JButton dica = new JButton("Dica (I)");
        dica.addActionListener(e -> agir('I'));
        debug.addActionListener(e -> agir('G'));
        JButton sair = new JButton("Sair (Q)");
        sair.addActionListener(e -> sair());
        botoes.add(bomba);
        botoes.add(esperar);
        botoes.add(dica);
        botoes.add(debug);
        botoes.add(sair);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.NORTH);
        mensagem.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        rodape.add(mensagem, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);

        for (char tecla : new char[]{'W', 'A', 'S', 'D', 'B', 'T', 'I', 'G', 'Q'}) {
            registrarTecla(tecla);
        }
        atualizar();
        pack();
        setMinimumSize(new java.awt.Dimension(660, 480));
        setLocationRelativeTo(inicio);
    }

    private void registrarTecla(final char tecla) {
        String acao = "comando-" + tecla;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(String.valueOf(tecla)), acao);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("shift " + tecla), acao);
        getRootPane().getActionMap().put(acao, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tecla == 'Q') {
                    sair();
                } else {
                    agir(tecla);
                }
            }
        });
    }

    private void agir(char acao) {
        if (partida.terminou()) {
            mostrarResultado();
            return;
        }
        try {
            String resposta = partida.agir(acao);
            mensagem.setText(resposta.isEmpty() ? " " : resposta);
        } catch (MovimentoInvalidoException | LimiteDeBombasAtingidoException | IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        }
        atualizar();
        if (partida.terminou()) {
            mostrarResultado();
        }
    }

    private void atualizar() {
        Personagem jogador = partida.getLabirinto().getPersonagem();
        atributos.setText(String.format("%s  |  %s  |  Vidas %d  |  Bombas %d  |  Alcance %d  |  Dicas %d",
                partida.getNome(), partida.isDificil() ? "Difícil" : "Fácil", jogador.getVidas(),
                jogador.getBombasSimultaneas(), jogador.getAlcanceExplosao(), partida.getDicasRestantes()));
        debug.setText(partida.isDebug() ? "DEBUG ligado (G)" : "DEBUG (G)");
        painel.repaint();
    }

    private void mostrarResultado() {
        String[] opcoes = {"Reiniciar Jogo", "Novo Jogo"};
        int escolha = JOptionPane.showOptionDialog(this,
                partida.venceu() ? "Você venceu!" : "Você perdeu!", "Fim da partida",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolha == 0) {
            partida.reiniciar();
            mensagem.setText("Partida reiniciada com o mesmo mapa e dificuldade.");
            atualizar();
        } else {
            voltarAoInicio();
        }
    }

    private void sair() {
        if (partida.terminou()) {
            mostrarResultado();
            return;
        }
        String[] opcoes = {"Salvar e sair", "Novo Jogo", "Reiniciar Jogo", "Continuar"};
        int escolha = JOptionPane.showOptionDialog(this, "O que deseja fazer?", "Sair da partida",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[3]);
        if (escolha == 0) {
            try {
                partida.salvar(new File("partida-bomberman.dat"));
                voltarAoInicio();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Não foi possível salvar.\n" + e.getMessage(),
                        "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
            }
        } else if (escolha == 1) {
            voltarAoInicio();
        } else if (escolha == 2) {
            partida.reiniciar();
            mensagem.setText("Partida reiniciada com o mesmo mapa e dificuldade.");
            atualizar();
        }
    }

    private void voltarAoInicio() {
        inicio.setVisible(true);
        dispose();
    }
}
