# Bomberman 2.0

Jogo em Java desenvolvido por Mariana Ferreira Tica e Luiz Pedro para o trabalho final de Programação Orientada a Objetos da UFPel, semestre 2026/2.

O objetivo é eliminar os inimigos com bombas, destruir caixotes e encontrar a saída. A etapa final acrescentará interface gráfica, execução em tempo real, pausa e ranking persistente.

## Estado atual

A primeira janela Swing já está disponível, com título e os botões Jogar, Ranking e Sair. Sair fecha a janela. Jogar e Ranking ficam desativados até suas próximas etapas.

A base clonada do [Bomberman original](https://github.com/marianatica/bomberman) funciona no console e por turnos. Inclui colisões, três tipos de inimigo, bombas, power-ups, saída, dicas, DEBUG e salvamento por serialização. As funcionalidades da etapa final estão detalhadas em [planejamento.md](planejamento.md).

O projeto usa um mapa-base quadrado de 13 × 13 em `src/bomberman/mapa.txt`. As posições de caixotes e inimigos são sorteadas a cada novo jogo. A mesma semente reproduz a disposição inicial ao reiniciar.

## Executar

Requisitos atuais são JDK 22 e Apache NetBeans com suporte a projetos Java Ant.

1. Clone este repositório.
   ```sh
   git clone https://github.com/marianatica/boomberman2.0.git
   ```
2. No NetBeans, use **File > Open Project** e selecione a pasta `boomberman2.0`.
3. Confira o JDK 22 nas propriedades do projeto e execute **Clean and Build**.
4. Use **Run Project** para abrir a janela inicial. A classe de entrada é `bomberman.TelaInicial`.
5. Para testar a versão de console, abra `Bomberman.java`, use **Run File** e digite os comandos na janela **Output**, pressionando Enter.

Após gerar o JAR, também é possível executar na pasta do projeto.

```sh
java -jar dist/Bomberman.jar
```

## Controles atuais

| Comando | Ação |
| --- | --- |
| W, A, S, D | Movimentar |
| B | Plantar bomba |
| T | Esperar um turno |
| I | Pedir dica |
| G | Alternar DEBUG |
| Q | Abrir opções de saída, salvamento e reinício |

Atualmente a bomba detona após cinco turnos posteriores ao plantio. A etapa final usará cinco segundos. No fácil há um inimigo comum e um rastreador. No difícil há dois comuns, um rastreador e um sabotador.

## Organização

| Arquivo ou classe | Responsabilidade |
| --- | --- |
| `Bomberman` | Entrada do programa e menus |
| `Partida` | Estado geral, dicas, reinício e persistência |
| `Labirinto` | Tabuleiro, colisões e atualização das regras |
| `ElementoLabirinto` | Posição e símbolo comuns às entidades |
| `Personagem`, `Inimigo` e subclasses | Jogador e comportamentos dos inimigos |
| `Bomba`, `Explosao`, `Caixote`, `Parede`, `PowerUp` e subclasses | Combate e cenário |
| `IDestrutivel` | Contrato de reação à explosão |
| `nbproject/` e `build.xml` | Configuração e compilação pelo NetBeans/Ant |

`partida-bomberman.dat` é gravado no diretório de execução. O jogo também consegue ler partidas antigas em `.txt`. Arquivos de partida são ignorados pelo Git.

## Entrega

Prazo informado no enunciado final é **08/12/2026 às 23h59**, no horário de Brasília. Código e apresentação representam 80% da avaliação, e o relatório representa 20%. A apresentação é obrigatória.

As tarefas e os critérios para concluir cada etapa estão em [planejamento.md](planejamento.md).
