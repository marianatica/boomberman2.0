# Planejamento do trabalho final de Bomberman

Prazo do enunciado é **08/12/2026 às 23h59**, no horário de Brasília. Este plano foi preparado em 03/12/2026 a partir do PDF do trabalho final e do código clonado do projeto original.

Mariana Ferreira Tica e Luiz Pedro devem combinar os responsáveis por cada etapa. As caixas são marcadas quando o resultado estiver implementado e verificado. Este arquivo será atualizado durante o desenvolvimento.

## Base existente

- [x] Clonar a versão do GitHub em um repositório próprio para a etapa final.
- [x] Preservar as classes de domínio, a interface `IDestrutivel` e as exceções personalizadas.
- [x] Manter um mapa-base de texto, com distribuição aleatória de caixotes e inimigos.
- [x] Dispor de movimento, colisões, bombas, três inimigos, power-ups, saída, dicas e DEBUG na versão por turnos.
- [x] Dispor de salvamento e carregamento por serialização de objetos.
- [ ] Validar novamente a compilação e a execução da base clonada no NetBeans dos integrantes.

## Decisões de implementação

- Usar Java e Swing, seguindo as classes e os exemplos estudados na disciplina. Conferir o material antes de introduzir componentes adicionais.
- Manter o mapa-base único de 13 × 13 solicitado pela Mariana. As dificuldades alteram os inimigos, e novos jogos sorteiam a distribuição dos elementos. O enunciado menciona diferentes mapas, portanto conferir se as distribuições do mesmo arquivo atendem à orientação dada em aula.
- Preservar as regras de domínio em classes próprias. A janela encaminha comandos e apresenta o estado da partida.
- Usar threads distintas para as rotinas dos inimigos e a temporização das bombas, com `Thread.sleep`, conforme o enunciado.
- Proposta para o ranking é ordenar vitórias pelo menor tempo ativo de conclusão. Pausas ficam fora desse tempo, e a dificuldade aparece no registro. Confirmar essa escolha com a dupla antes de implementar o ranking.
- Atualizar o README conforme o comportamento for implementado, incluindo comandos e arquivos necessários à execução.

## 1. Preparação e organização — 03/12

- [ ] Conferir as alterações do projeto original que precisam fazer parte da versão final.
- [ ] Combinar a divisão de tarefas entre os integrantes e registrar os responsáveis neste arquivo.
- [ ] Confirmar os componentes Swing e os recursos de concorrência apresentados pelo professor.
- [ ] Compilar o projeto com JDK 22 e executar o menu de console como referência.
- [ ] Identificar os métodos que dependem de turnos e separar comandos do jogador da atualização de tempo.
- [ ] Registrar no código a responsabilidade das classes novas e reutilizar os métodos existentes quando preservarem as regras.

Pronto quando a dupla conseguir executar a mesma base e houver uma divisão clara das alterações.

## 2. Interface gráfica — 03 e 04/12

- [x] Criar a janela inicial com Jogar, Ranking e Sair.
- [x] Abrir a janela pelo projeto e testar o fechamento pelo botão Sair.
- [ ] Habilitar Jogar e Ranking ao integrar seus respectivos fluxos.
- [ ] Criar a configuração de partida com nome, dificuldade e opção de carregar jogo salvo.
- [ ] Desenhar o mapa com jogador, paredes, caixotes, inimigos, bombas, fogo, itens e saída.
- [ ] Exibir vidas, capacidade de bombas, alcance e dicas restantes.
- [ ] Ligar W/A/S/D e B aos comandos da partida e garantir que funcionem após cliques nos botões.
- [ ] Impedir deslocamento diagonal, saída do mapa e passagem por obstáculos.
- [ ] Criar os botões de Pausar/Continuar, Dica, DEBUG e Sair durante a partida.
- [ ] Exibir vitória e derrota com Reiniciar Jogo e Novo Jogo.
- [ ] Ao reiniciar, recuperar a dificuldade e as posições iniciais. Ao escolher Novo Jogo, voltar à janela inicial.
- [ ] Ao sair da partida ou fechar a janela, oferecer salvar ou encerrar e tratar cancelamento da operação.
- [ ] Mostrar erros de entrada e de arquivo em mensagens compreensíveis na interface.

Pronto quando for possível iniciar, controlar, reiniciar e encerrar a partida pela janela.

## 3. Tempo real, threads e pausa — 04 e 05/12

- [ ] Substituir a contagem de cinco turnos por cinco segundos ativos por bomba.
- [ ] Movimentar inimigos automaticamente, mesmo sem teclas pressionadas, mantendo o comum mais lento.
- [ ] Criar as rotinas de patrulha e de bombas em threads separadas, com pausas curtas por `Thread.sleep`.
- [ ] Manter a janela responsiva durante essas rotinas. Atualizar componentes Swing na thread de eventos.
- [ ] Proteger o estado compartilhado entre comandos, movimentos, detonações e renderização usando os mecanismos estudados.
- [ ] Pausar inimigos, bombas e tempo ativo do jogador juntos.
- [ ] Ao continuar, preservar o tempo que restava nos fusíveis e retomar os movimentos.
- [ ] Encerrar as rotinas da fase anterior ao morrer, reiniciar, carregar outra partida, voltar ao menu ou fechar o programa.
- [ ] Evitar rotinas duplicadas depois de pausar, carregar ou reiniciar várias vezes.
- [ ] Evitar que uma ação agendada na fase anterior altere uma fase recém-criada.

Pronto quando bombas e inimigos evoluírem sem ação do usuário, a pausa congelar as rotinas e a janela continuar respondendo.

## 4. Regras e interação — 05/12

- [ ] Confirmar início com três vidas, uma bomba simultânea e alcance de uma célula.
- [ ] Confirmar sorteio de caixotes e inimigos com espaço inicial para o jogador.
- [ ] Confirmar fácil sem sabotador e difícil com os três tipos de inimigo.
- [ ] Validar movimento aleatório do comum e perseguição do rastreador na linha ou coluna sem obstáculos.
- [ ] Adaptar a sabotagem à metade inicial dos cinco segundos, guardando o estado de armadilha e seu disfarce visual.
- [ ] Detonar a armadilha no contato do jogador ou quando atingida por uma explosão.
- [ ] Validar cruz da explosão, bloqueio por parede e interrupção depois de destruir um caixote.
- [ ] Validar detonação em cadeia e limite de bombas simultâneas.
- [ ] Exibir fogo por um intervalo definido e aplicar dano de forma consistente enquanto estiver ativo.
- [ ] Aplicar dano letal aos inimigos, retirar os eliminados e evitar várias perdas de vida na mesma ocorrência.
- [ ] Ao tocar um inimigo ou ser atingido, reiniciar a fase com uma vida a menos. Encerrar a partida ao chegar a zero.
- [ ] Revelar e aplicar os dois tipos de power-up e liberar a saída escondida.
- [ ] Permitir vitória apenas ao alcançar a saída, eliminar todos os inimigos e sobreviver.
- [ ] Alterar a dica para receber linha e coluna informadas pelo jogador, validar os limites e consultar a proximidade dessa posição.
- [ ] Manter o limite de três dicas por jogo e informar claramente o resultado da consulta.
- [ ] Fazer o DEBUG revelar itens e saída preservando os obstáculos e as regras da partida.
- [ ] Revisar o uso de `IDestrutivel`, herança e polimorfismo para que os conceitos possam ser demonstrados no código.

Pronto quando as regras do PDF puderem ser demonstradas na interface gráfica.

## 5. Persistência e ranking — 06/12

- [ ] Salvar o estado consistente da partida durante uma pausa controlada.
- [ ] Incluir nome, dificuldade, disposição inicial, posição atual, vidas, melhorias, dicas, inimigos, bombas, armadilhas e tempos restantes.
- [ ] Guardar o tempo ativo usado no ranking e definir o estado de pausa ao carregar.
- [ ] Serializar dados do jogo e recriar as threads ao restaurar a partida.
- [ ] Preservar a leitura dos arquivos já suportados, definindo a conversão de bombas antigas contadas em turnos para tempo restante.
- [ ] Tratar arquivo ausente, inválido, incompatível e falha de gravação com mensagens na janela.
- [ ] Implementar o critério de ranking combinado e exibir os dez melhores em ordem.
- [ ] Gravar nome, resultado, dificuldade e tempo ou pontuação em arquivo externo.
- [ ] Registrar cada conclusão elegível uma única vez, inclusive após salvar e carregar.
- [ ] Validar leitura de ranking vazio ou ausente, empates e integridade do arquivo.

Pronto quando fechar e reabrir o programa preservar ranking e partida salva, sem duplicar rotinas ou resultados.

## 6. Testes completos — 06 e 07/12

- [ ] Compilar a partir de uma cópia limpa do repositório.
- [ ] Executar pelo NetBeans e pelo JAR, verificando que o mapa está incluído.
- [ ] Testar o fluxo de nome e dificuldades, bem como entradas vazias ou inválidas.
- [ ] Cronometrar os cinco segundos das bombas e testar múltiplas bombas simultâneas.
- [ ] Pausar no meio do fusível, esperar e confirmar a contagem restante ao continuar.
- [ ] Confirmar movimentos automáticos e os comportamentos dos três inimigos.
- [ ] Testar colisões, fogo, armadilha, cadeia de explosões, coleta de itens e limite de bombas.
- [ ] Testar as três dicas, uma quarta tentativa e coordenadas fora do mapa.
- [ ] Testar DEBUG, perda de vida, derrota, reinício do mesmo mapa e retorno ao início.
- [ ] Completar uma partida até a vitória em cada dificuldade.
- [ ] Salvar com bombas ativas, fechar, carregar e confirmar posições e fusíveis.
- [ ] Repetir reinício, pausa e carregamento para detectar threads antigas ou duplicadas.
- [ ] Conferir atualização e ordenação dos dez melhores após reabrir o programa.
- [ ] Corrigir falhas encontradas e repetir os testes afetados.

Pronto quando os fluxos principais terminarem sem travar a janela, perder estado ou produzir erros inesperados.

## 7. Relatório e apresentação — 07/12

- [ ] Preparar o relatório no formato de TCC indicado pelo professor.
- [ ] Incluir capa com nomes completos, sumário e introdução.
- [ ] Atualizar o diagrama de classes com herança, interfaces e relações entre modelo, janela e rotinas.
- [ ] Explicar onde foram usados composição, encapsulamento, herança, polimorfismo, interface, exceções, arquivos e threads.
- [ ] Descrever as etapas reais de desenvolvimento e as decisões sobre pausa, ranking e salvamento.
- [ ] Registrar SO, JDK, IDE e passos para compilar e executar.
- [ ] Incluir imagens reais das janelas, da partida e do ranking.
- [ ] Relatar dificuldades, sugestões para próximos semestres e conclusão.
- [ ] Conferir a formatação do documento e abrir os arquivos finais para revisão.
- [ ] Ensaiar a demonstração com os dois integrantes e revisar os métodos que cada um apresentará.
- [ ] Treinar perguntas sobre as rotinas paralelas, estado compartilhado, serialização e conceitos de POO.
- [ ] Confirmar o horário de apresentação com o professor.

Pronto quando o relatório descrever o código entregue e os dois integrantes conseguirem explicar suas regras e decisões.

## 8. Entrega — 08/12, até 23h59

- [ ] Conferir o enunciado e os avisos recentes da disciplina antes de fechar a entrega.
- [ ] Atualizar README e este planejamento com o estado final.
- [ ] Conferir os commits e integrar a versão validada à branch de entrega.
- [ ] Preparar código-fonte compilável, recursos necessários e relatório no formato solicitado.
- [ ] Abrir o pacote de entrega em outra pasta e testar a compilação e execução.
- [ ] Conferir que arquivos locais de IDE, partidas de teste e temporários ficaram fora do pacote.
- [ ] Enviar os arquivos no e-Aula e verificar o registro de envio antes das 23h59.
- [ ] Guardar uma cópia do pacote efetivamente enviado e do identificador do commit correspondente.

A entrega estará concluída após a confirmação de envio no e-Aula. A apresentação obrigatória deverá ser realizada no horário marcado.
