# Bomberman 2.0

Jogo em Java de Mariana Ferreira Tica e Luiz Pedro Stein Aires. Destrua caixotes, elimine todos os inimigos e encontre a saída escondida para vencer.

## Como executar

Requisitos: **JDK 22** e Apache NetBeans com suporte a projetos Java Ant.

1. Clone este repositório ou [baixe o ZIP](https://github.com/marianatica/boomberman2.0/archive/refs/heads/main.zip) e extraia o arquivo.
2. No NetBeans, use **File > Open Project** e selecione a pasta que contém `build.xml`.
3. Execute **Clean and Build** e depois **Run Project**.
4. Clique em **Jogar**, informe seu nome e escolha a dificuldade.

A classe principal é `bomberman.TelaInicial`.

Com o Apache Ant disponível no terminal, também é possível compilar e executar na pasta do projeto:

```sh
ant clean jar
java -jar dist/Bomberman.jar
```

O mapa e as imagens estão incluídos no JAR.

## Controles

| Tecla | Ação |
| --- | --- |
| W/A/S/D ou setas | Movimentar |
| B | Plantar bomba |
| Espaço | Pausar ou continuar |
| I | Consultar uma dica por linha e coluna, de 0 a 12 |
| G | Ativar ou desativar o DEBUG, revelando conteúdos dos caixotes |
| Q | Abrir opções para salvar e sair, reiniciar, voltar ao menu ou continuar |

As ações também estão disponíveis nos botões da janela. Há três dicas por partida; cada consulta informa se existe um power-up escondido a até três células da posição escolhida.

## Regras

- Um mapa-base de **13 × 13**, com caixotes e inimigos distribuídos aleatoriamente. Reiniciar recupera a mesma distribuição inicial.
- O jogador começa com **três vidas**, **uma bomba simultânea** e **alcance de uma célula**. Perder uma vida reinicia a fase com as vidas restantes.
- Fácil: um inimigo comum e um rastreador. Difícil: dois comuns, um rastreador e um sabotador.
- As bombas detonam após **cinco segundos ativos**. A explosão se propaga em cruz, para nas paredes e destrói o primeiro caixote de cada direção. Pode detonar outras bombas em cadeia.
- O sabotador pode transformar uma bomba em armadilha disfarçada de caixote. Ela detona ao contato do jogador ou ao ser atingida por uma explosão.
- Power-ups aumentam o alcance e a quantidade de bombas simultâneas.
- A saída só permite vencer após eliminar todos os inimigos, com o jogador vivo.
- Pausar congela inimigos, fusíveis e tempo da partida.

## Salvamento e ranking

Use **Salvar e sair** para guardar a partida. No menu, entre em **Jogar > Carregar jogo salvo** para restaurá-la em pausa.

Os arquivos ficam na pasta de execução do programa:

- `partida-bomberman.dat`: partida salva.
- `ranking-bomberman.dat`: até dez vitórias, ordenadas pelo menor tempo ativo, com nome e dificuldade.

Use **Ranking** no menu inicial para consultar os resultados. Para carregar a mesma partida, execute o programa na pasta em que ela foi salva.
