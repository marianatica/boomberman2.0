# Bomberman 2.0

Jogo em Java de Mariana Ferreira Tica e Luiz Pedro para o trabalho final de Programação Orientada a Objetos da UFPel, semestre 2026/2. O objetivo é eliminar todos os inimigos e alcançar a saída escondida em um caixote.

## Executar

Requisitos: **JDK 22** e Apache NetBeans com suporte a projetos Java Ant.

1. Clone `https://github.com/marianatica/boomberman2.0.git` e selecione a branch que deseja testar.
2. No NetBeans, use **File > Open Project** e selecione a pasta do projeto.
3. Confira o JDK nas propriedades e execute **Clean and Build**.
4. Use **Run Project**. A classe principal é `bomberman.TelaInicial`.
5. Clique em **Jogar**, informe seu nome e escolha Fácil ou Difícil. **Carregar jogo salvo** restaura a partida em pausa.

Depois da compilação, também é possível executar `java -jar dist/Bomberman.jar`. O mapa e as imagens estão incluídos no JAR. A classe `Bomberman` conserva a versão anterior de console e por turnos; a versão final gráfica começa em `TelaInicial`.

## Controles da versão gráfica

| Tecla ou botão | Ação |
| --- | --- |
| W/A/S/D ou setas | Movimentar; segurar a tecla repete o movimento |
| B | Plantar bomba, respeitando a capacidade atual |
| Espaço | Pausar/continuar inimigos, bombas e relógio |
| I | Consultar linha e coluna, de 0 a 12; até três dicas |
| G | Mostrar/esconder conteúdos dos caixotes no DEBUG |
| Q | Salvar e sair, Reiniciar Jogo, Novo Jogo ou Continuar |

As mesmas ações estão disponíveis nos botões abaixo do mapa. A dica consulta power-ups escondidos a até três células da posição informada. Cancelar a consulta não consome uma dica. Novo Jogo retorna ao menu inicial; Sair nesse menu pede confirmação e oferece salvar se houver uma partida ainda em andamento. O botão de fechar a janela segue as mesmas opções.

## Regras e funcionamento

- Um único mapa-base de **13 × 13**, em `src/bomberman/mapa.txt`. Cada novo jogo sorteia caixotes e inimigos; reiniciar usa a mesma semente e recupera a distribuição inicial.
- Início com três vidas, uma bomba simultânea e alcance de uma célula. Perder uma vida reinicia a fase com as vidas restantes; Reiniciar Jogo restaura três vidas, melhorias iniciais e três dicas.
- Fácil: um inimigo comum e um rastreador. Difícil: dois comuns, um rastreador e um sabotador. O comum anda a cada segundo; os demais, a cada meio segundo. Cada inimigo possui uma thread.
- Bombas detonam após **cinco segundos ativos**. A explosão segue em cruz, para na parede e destrói o primeiro caixote encontrado em cada direção. Bombas atingidas detonam em cadeia. O fogo permanece por 650 ms ativos.
- O sabotador pode transformar uma bomba em armadilha durante a primeira metade do fusível. A armadilha fica disfarçada de caixote e detona com o contato do jogador ou com uma explosão.
- Os itens aumentam alcance e capacidade de bombas. A saída só permite vencer depois que todos os inimigos forem eliminados, com o jogador vivo.
- Uma thread gerencia as bombas. O estado compartilhado é coordenado pela `Partida`; os componentes Swing são atualizados na thread de eventos. Pausas não contam no tempo de jogo.

Paredes, chão, caixotes, jogador e inimigos usam as imagens existentes. Bombas (`B`), fogo (`+`), itens (`A`, `M`) e saída (`E`) usam símbolos visíveis quando não há imagem disponível.

## Salvamento e ranking

Os arquivos são criados no **diretório de execução**, não dentro do JAR:

- `partida-bomberman.dat`: estado serializado, com posições, vidas, melhorias, dicas, bombas, armadilhas, fusíveis e tempo ativo. Carregar começa em pausa. Threads são recriadas; não são serializadas. Há compatibilidade com o salvamento anterior em `.dat` e `.txt`.
- `ranking-bomberman.dat`: até dez vitórias, ordenadas pelo menor tempo ativo, mostrando jogador e dificuldade. Empates mantêm a ordem de registro. A mesma partida salva não gera registros repetidos.

Esses dados e as configurações privadas do NetBeans são ignorados pelo Git. Salvar e carregar na pasta de outra cópia do projeto utiliza os arquivos daquela pasta.

## Classes principais

| Classe | Responsabilidade |
| --- | --- |
| `TelaInicial`, `TelaConfiguracao`, `TelaRanking` | Menu, nome/dificuldade, carregamento e tabela de resultados |
| `TelaJogo`, `PainelJogo` | Comandos, mensagens e desenho do estado da partida |
| `Partida` | Estado geral, tempo ativo, pausa, threads, dicas, reinício e serialização |
| `Labirinto` | Mapa, colisões, fogo, detonações, coleta e condições de vitória |
| `ElementoLabirinto` | Posição e símbolo comuns às entidades |
| `Personagem`, `Inimigo` e subclasses | Jogador e comportamentos dos inimigos |
| `Bomba`, `Explosao`, `Caixote`, `Parede`, `PowerUp` e subclasses | Combate e cenário |
| `IDestrutivel` | Contrato de reação à explosão |
| `Ranking`, `RegistroRanking` | Persistência e ordenação das vitórias |

## Verificação e entrega

Em 08/12/2026, o projeto compilou com JDK 22/Ant e o JAR foi aberto para conferir menu, configuração, mapa, DEBUG, pausa, dica, derrota, salvamento e carregamento. Testes controlados verificaram regras de combate, fusíveis, estado salvo, encerramento das threads e ranking. **Isso não substitui terminar uma partida manualmente em cada dificuldade nem conferir a execução no NetBeans dos integrantes.**

O prazo do enunciado é **08/12/2026 às 23h59**, horário de Brasília. Código e apresentação representam 80% da avaliação; relatório, 20%. O relatório atualizado e o ensaio da apresentação continuam pendentes. O relatório fica fora deste repositório, conforme a organização solicitada.

Consulte [planejamento.md](planejamento.md) para as tarefas verificadas e as pendências de entrega.
