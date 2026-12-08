package bomberman;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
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
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;

/** A janela envia comandos ao modelo; apenas a thread de eventos altera os componentes. */
public class TelaJogo extends JFrame {
    private final JFrame inicio;
    private final Partida partida;
    private final PainelJogo painel;
    private final JLabel atributos = new JLabel();
    private final JLabel mensagem = new JLabel("W/A/S/D ou setas: mover | B: bomba de 5s | Espaço: pausar");
    private final JButton debug = new JButton("DEBUG (G)");
    private final JButton pausa = new JButton("Pausar");
    private final Timer atualizacao;
    private char direcaoAtual;
    private long ultimoMovimento;
    private boolean dialogoAberto;
    private boolean resultadoAberto;

    public TelaJogo(JFrame inicio, Partida partida) {
        this(inicio, partida, false);
    }

    public TelaJogo(JFrame inicio, Partida partida, boolean carregarPausada) {
        super("Bomberman 2.0 — " + partida.getNome());
        this.inicio = inicio;
        this.partida = partida;
        painel = new PainelJogo(partida);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        JPanel cabecalho = new JPanel(new BorderLayout(0, 6));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        cabecalho.add(atributos, BorderLayout.NORTH);
        add(cabecalho, BorderLayout.NORTH);
        JPanel centro = new JPanel(new java.awt.GridBagLayout());
        centro.add(painel);
        JScrollPane tabuleiro = new JScrollPane(centro);
        tabuleiro.setPreferredSize(new Dimension(528, 528));
        add(tabuleiro, BorderLayout.CENTER);

        JButton bomba = new JButton("Bomba (B)");
        bomba.addActionListener(e -> agir('B'));
        pausa.addActionListener(e -> alternarPausa());
        JButton dica = new JButton("Dica (I)");
        dica.addActionListener(e -> pedirDica());
        debug.addActionListener(e -> alternarDebug());
        JButton sair = new JButton("Sair (Q)");
        sair.addActionListener(e -> sair());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
        botoes.add(bomba);
        botoes.add(pausa);
        botoes.add(dica);
        botoes.add(debug);
        botoes.add(sair);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.NORTH);
        mensagem.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        rodape.add(mensagem, BorderLayout.SOUTH);
        add(rodape, BorderLayout.SOUTH);

        registrarMovimento(KeyEvent.VK_W, 'W');
        registrarMovimento(KeyEvent.VK_UP, 'W');
        registrarMovimento(KeyEvent.VK_S, 'S');
        registrarMovimento(KeyEvent.VK_DOWN, 'S');
        registrarMovimento(KeyEvent.VK_A, 'A');
        registrarMovimento(KeyEvent.VK_LEFT, 'A');
        registrarMovimento(KeyEvent.VK_D, 'D');
        registrarMovimento(KeyEvent.VK_RIGHT, 'D');
        registrarAcao(KeyEvent.VK_B, "bomba", () -> agir('B'));
        registrarAcao(KeyEvent.VK_SPACE, "pausar", () -> alternarPausa());
        registrarAcao(KeyEvent.VK_I, "dica", () -> pedirDica());
        registrarAcao(KeyEvent.VK_G, "debug", () -> alternarDebug());
        registrarAcao(KeyEvent.VK_Q, "sair", () -> sair());
        // JButton normalmente usa Espaço para clicar; aqui Espaço sempre controla a pausa.
        for (java.awt.Component componente : botoes.getComponents()) {
            JButton botao = (JButton) componente;
            botao.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "pausar-janela");
            botao.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), "ignorar-solta");
            botao.getActionMap().put("pausar-janela", getRootPane().getActionMap().get("pausar"));
        }


        atualizacao = new Timer(40, e -> atualizarJogo());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                partida.iniciar();
                if (carregarPausada) {
                    partida.pausar();
                    mensagem.setText("Partida carregada em pausa. Clique em Continuar para jogar.");
                }
                atualizacao.start();
                atualizar();
            }
            @Override
            public void windowClosing(WindowEvent e) { sair(); }
            @Override
            public void windowDeactivated(WindowEvent e) { direcaoAtual = 0; }
        });
        atualizar();
        pack();
        setMinimumSize(new Dimension(690, 480));
        setSize(Math.max(getWidth(), 690), Math.min(getHeight(),
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height));
        setLocationRelativeTo(inicio);
    }

    private void registrarAcao(int tecla, String nome, Runnable acao) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tecla, 0), nome);
        getRootPane().getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!dialogoAberto && !resultadoAberto) { acao.run(); }
            }
        });
    }

    private void registrarMovimento(int tecla, char direcao) {
        registrarAcao(tecla, "mover-" + tecla, () -> {
            if (!partida.isPausada()) {
                if (direcaoAtual != direcao) {
                    agir(direcao);
                    ultimoMovimento = System.nanoTime();
                }
                direcaoAtual = direcao;
            }
        });
        String soltar = "soltar-" + tecla;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tecla, 0, true), soltar);
        getRootPane().getActionMap().put(soltar, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (direcaoAtual == direcao) { direcaoAtual = 0; }
            }
        });
    }

    private void atualizarJogo() {
        if (!isDisplayable() || dialogoAberto || resultadoAberto) { return; }
        if (direcaoAtual != 0 && !partida.isPausada()
                && System.nanoTime() - ultimoMovimento >= 120_000_000L) {
            ultimoMovimento = System.nanoTime();
            agir(direcaoAtual);
        }
        String aviso = partida.consumirAviso();
        if (!aviso.isEmpty()) { mensagem.setText(aviso); direcaoAtual = 0; }
        atualizar();
        if (partida.terminou()) { mostrarResultado(); }
    }

    private void agir(char acao) {
        if (partida.terminou()) { return; }
        try {
            String resposta = partida.agir(acao);
            if (!resposta.isEmpty()) { mensagem.setText(resposta); direcaoAtual = 0; }
        } catch (MovimentoInvalidoException | LimiteDeBombasAtingidoException | IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
        }
        atualizar();
    }

    private void alternarPausa() {
        direcaoAtual = 0;
        if (partida.isPausada()) {
            partida.continuar();
            mensagem.setText("Partida em andamento.");
        } else {
            partida.pausar();
            mensagem.setText("Em pausa: inimigos e bombas estão parados.");
        }
        atualizar();
    }

    private void alternarDebug() {
        partida.alternarDebug();
        atualizar();
    }

    private void pedirDica() {
        if (partida.terminou()) { return; }
        boolean estavaPausada = partida.isPausada();
        partida.pausar();
        direcaoAtual = 0;
        dialogoAberto = true;
        try {
            int limite = partida.criarMapaVisual().length - 1;
            JSpinner linha = new JSpinner(new SpinnerNumberModel(0, 0, limite, 1));
            JSpinner coluna = new JSpinner(new SpinnerNumberModel(0, 0, limite, 1));
            JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
            campos.add(new JLabel("Linha (0 a " + limite + ")")); campos.add(linha);
            campos.add(new JLabel("Coluna (0 a " + limite + ")")); campos.add(coluna);
            if (JOptionPane.showConfirmDialog(this, campos, "Consultar posição — dicas restantes: "
                    + partida.getDicasRestantes(), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                linha.commitEdit(); coluna.commitEdit();
                String resposta = partida.pedirDica((Integer) linha.getValue(), (Integer) coluna.getValue());
                mensagem.setText(resposta);
                JOptionPane.showMessageDialog(this, resposta, "Dica", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException | java.text.ParseException e) {
            mensagem.setText(e.getMessage());
        } finally {
            dialogoAberto = false;
            if (!estavaPausada && !partida.terminou()) { partida.continuar(); }
            atualizar();
        }
    }

    private void atualizar() {
        atributos.setText(partida.getResumo());
        pausa.setText(partida.isPausada() ? "Continuar" : "Pausar");
        debug.setText(partida.isDebug() ? "DEBUG ligado (G)" : "DEBUG (G)");
        painel.repaint();
    }

    private void mostrarResultado() {
        resultadoAberto = true;
        direcaoAtual = 0;
        partida.parar();
        try {
            if (partida.venceu()) {
                boolean gravado = false;
                while (!gravado) {
                    try {
                        new Ranking(new File("ranking-bomberman.dat")).registrar(partida);
                        gravado = true;
                    } catch (IOException e) {
                        if (JOptionPane.showConfirmDialog(this, "Não foi possível registrar a vitória.\n"
                                + e.getMessage() + "\nTentar novamente?", "Erro no ranking",
                                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) { break; }
                    }
                }
            }
            String[] opcoes = {"Reiniciar Jogo", "Novo Jogo"};
            int escolha = JOptionPane.showOptionDialog(this,
                    partida.venceu() ? "Você venceu!" : "Você perdeu!", "Fim da partida",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);
            if (escolha == 0) {
                partida.reiniciar(); partida.iniciar();
                mensagem.setText("Partida reiniciada com o mesmo mapa e dificuldade.");
                atualizar();
            } else { voltarAoInicio(); }
        } finally { resultadoAberto = false; }
    }

    private void sair() {
        if (dialogoAberto || resultadoAberto) { return; }
        if (partida.terminou()) { mostrarResultado(); return; }
        boolean estavaPausada = partida.isPausada();
        partida.pausar();
        direcaoAtual = 0;
        dialogoAberto = true;
        try {
            String[] opcoes = {"Salvar e sair", "Reiniciar Jogo", "Novo Jogo", "Continuar"};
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
                partida.reiniciar(); partida.continuar();
                mensagem.setText("Partida reiniciada com o mesmo mapa e dificuldade.");
                estavaPausada = false;
            } else if (escolha == 2) { voltarAoInicio(); }
        } finally {
            dialogoAberto = false;
            if (isDisplayable() && !estavaPausada && !partida.terminou()) { partida.continuar(); }
            atualizar();
        }
    }

    private void voltarAoInicio() {
        partida.parar();
        if (inicio instanceof TelaInicial) {
            ((TelaInicial) inicio).guardarPartida(partida);
        }
        inicio.setVisible(true);
        dispose();
    }

    @Override
    public void dispose() {
        atualizacao.stop();
        partida.parar();
        super.dispose();
    }
}
