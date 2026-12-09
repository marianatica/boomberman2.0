# Planejamento do trabalho final de Bomberman

Prazo do enunciado é **08/12/2026 às 23h59**, no horário de Brasília. Plano preparado em 03/12/2026 e atualizado em 08/12/2026 após integrar as alterações do colaborador e a versão gráfica em tempo real.

Mariana Ferreira Tica e Luiz Pedro devem combinar os responsáveis por cada etapa. As caixas são marcadas quando o resultado estiver implementado e verificado. Este arquivo será atualizado durante o desenvolvimento.

## Base existente

- [x] Clonar a versão do GitHub em um repositório próprio para a etapa final.
- [x] Preservar as classes de domínio, a interface `IDestrutivel` e as exceções personalizadas.
- [x] Manter um mapa-base de texto, com distribuição aleatória de caixotes e inimigos.
- [x] Dispor de movimento, colisões, bombas, três inimigos, power-ups, saída, dicas e DEBUG na versão por turnos.
- [x] Dispor de salvamento e carregamento por serialização de objetos.
- [x] Validar novamente a compilação limpa no NetBeans deste computador. O outro integrante deve conferir seu ambiente.

## Decisões de implementação

- Usar Java e Swing, seguindo as classes e os exemplos estudados na disciplina. Conferir o material antes de introduzir componentes adicionais.
- Manter o mapa-base único de 13 × 13 solicitado pela Mariana. As dificuldades alteram os inimigos, e novos jogos sorteiam a distribuição dos elementos. O enunciado menciona diferentes mapas, portanto conferir se as distribuições do mesmo arquivo atendem à orientação dada em aula.
- Preservar as regras de domínio em classes próprias. A janela encaminha comandos e apresenta o estado da partida.
- Usar threads distintas para as rotinas dos inimigos e a temporização das bombas, com `Thread.sleep`, conforme o enunciado.
- Ranking implementado por menor tempo ativo das vitórias. Pausas ficam fora desse tempo; a dificuldade aparece no registro. Empates mantêm a ordem de registro.
- Atualizar o README conforme o comportamento for implementado, incluindo comandos e arquivos necessários à execução.

## 1. Preparação e organização — 03/12

- [x] Conferir as alterações do projeto original que precisam fazer parte da versão final.
- [ ] Combinar a divisão de tarefas entre os integrantes e registrar os responsáveis neste arquivo.
- [ ] Confirmar os componentes Swing e os recursos de concorrência apresentados pelo professor.
- [ ] Compilar o projeto com JDK 22 e executar o menu de console como referência.
- [x] Identificar os métodos que dependem de turnos e separar comandos do jogador da atualização de tempo.
- [x] Registrar no código a responsabilidade das classes novas e reutilizar os métodos existentes quando preservarem as regras.

Pronto quando a dupla conseguir executar a mesma base e houver uma divisão clara das alterações.

## 2. Interface gráfica — 03 e 04/12

- [x] Criar a janela inicial com Jogar, Ranking e Sair.
- [x] Abrir a janela pelo projeto e testar o fechamento pelo botão Sair.
- [x] Habilitar Jogar e Ranking ao integrar seus respectivos fluxos.
- [x] Criar a configuração de partida com nome, dificuldade e opção de carregar jogo salvo.
- [x] Desenhar o mapa com jogador, paredes, caixotes, inimigos, bombas, fogo, itens e saída.
- [x] Exibir vidas, capacidade de bombas, alcance e dicas restantes.
- [x] Ligar W/A/S/D e B aos comandos da partida e garantir que funcionem após cliques nos botões.
- [x] Impedir deslocamento diagonal, saída do mapa e passagem por obstáculos.
- [x] Criar os botões de Pausar/Continuar, Dica, DEBUG e Sair durante a partida.
- [x] Exibir vitória e derrota com Reiniciar Jogo e Novo Jogo.
- [x] Ao reiniciar, recuperar a dificuldade e as posições iniciais. Ao escolher Novo Jogo, voltar à janela inicial.
- [x] Ao sair da partida ou fechar a janela, oferecer salvar ou encerrar e tratar cancelamento da operação.
- [x] Mostrar erros de entrada e de arquivo em mensagens compreensíveis na interface.

Pronto quando for possível iniciar, controlar, reiniciar e encerrar a partida pela janela.

## 3. Tempo real, threads e pausa — 04 e 05/12

- [x] Substituir a contagem de cinco turnos por cinco segundos ativos por bomba.
- [x] Movimentar inimigos automaticamente, mesmo sem teclas pressionadas, mantendo o comum mais lento.
- [x] Criar as rotinas de patrulha e de bombas em threads separadas, com pausas curtas por `Thread.sleep`.
- [x] Manter a janela responsiva durante essas rotinas. Atualizar componentes Swing na thread de eventos.
- [x] Proteger o estado compartilhado entre comandos, movimentos, detonações e renderização usando os mecanismos estudados.
- [x] Pausar inimigos, bombas e tempo ativo do jogador juntos.
- [x] Ao continuar, preservar o tempo que restava nos fusíveis e retomar os movimentos.
- [x] Encerrar as rotinas da fase anterior ao morrer, reiniciar, carregar outra partida, voltar ao menu ou fechar o programa.
- [x] Evitar rotinas duplicadas depois de pausar, carregar ou reiniciar várias vezes.
- [x] Evitar que uma ação agendada na fase anterior altere uma fase recém-criada.

Pronto quando bombas e inimigos evoluírem sem ação do usuário, a pausa congelar as rotinas e a janela continuar respondendo.

## 4. Regras e interação — 05/12

- [x] Confirmar início com três vidas, uma bomba simultânea e alcance de uma célula.
- [x] Confirmar sorteio de caixotes e inimigos com espaço inicial para o jogador.
- [x] Confirmar fácil sem sabotador e difícil com os três tipos de inimigo.
- [x] Validar movimento aleatório do comum e perseguição do rastreador na linha ou coluna sem obstáculos.
- [x] Adaptar a sabotagem à metade inicial dos cinco segundos, guardando o estado de armadilha e seu disfarce visual.
- [x] Detonar a armadilha no contato do jogador ou quando atingida por uma explosão.
- [x] Validar cruz da explosão, bloqueio por parede e interrupção depois de destruir um caixote.
- [x] Validar detonação em cadeia e limite de bombas simultâneas.
- [x] Exibir fogo por um intervalo definido e aplicar dano de forma consistente enquanto estiver ativo.
- [x] Aplicar dano letal aos inimigos, retirar os eliminados e evitar várias perdas de vida na mesma ocorrência.
- [x] Ao tocar um inimigo ou ser atingido, reiniciar a fase com uma vida a menos. Encerrar a partida ao chegar a zero.
- [x] Revelar e aplicar os dois tipos de power-up e liberar a saída escondida.
- [x] Permitir vitória apenas ao alcançar a saída, eliminar todos os inimigos e sobreviver.
- [x] Alterar a dica para receber linha e coluna informadas pelo jogador, validar os limites e consultar a proximidade dessa posição.
- [x] Manter o limite de três dicas por jogo e informar claramente o resultado da consulta.
- [x] Fazer o DEBUG revelar itens e saída preservando os obstáculos e as regras da partida.
- [x] Revisar o uso de `IDestrutivel`, herança e polimorfismo para que os conceitos possam ser demonstrados no código.

Pronto quando as regras do PDF puderem ser demonstradas na interface gráfica.

## 5. Persistência e ranking — 06/12

- [x] Salvar o estado consistente da partida durante uma pausa controlada.
- [x] Incluir nome, dificuldade, disposição inicial, posição atual, vidas, melhorias, dicas, inimigos, bombas, armadilhas e tempos restantes.
- [x] Guardar o tempo ativo usado no ranking e definir o estado de pausa ao carregar.
- [x] Serializar dados do jogo e recriar as threads ao restaurar a partida.
- [x] Preservar a leitura dos arquivos já suportados, definindo a conversão de bombas antigas contadas em turnos para tempo restante.
- [x] Tratar arquivo ausente, inválido, incompatível e falha de gravação com mensagens na janela.
- [x] Implementar ranking por menor tempo ativo de vitória e exibir os dez melhores em ordem.
- [x] Gravar nome, resultado, dificuldade e tempo ou pontuação em arquivo externo.
- [x] Registrar cada conclusão elegível uma única vez, inclusive após salvar e carregar.
- [x] Validar leitura de ranking vazio ou ausente, empates e integridade do arquivo.

Pronto quando fechar e reabrir o programa preservar ranking e partida salva, sem duplicar rotinas ou resultados.

## 6. Testes completos — 06 e 07/12

- [x] Compilar os fontes e recursos em outra pasta, sem configurações privadas nem classes previamente compiladas.
- [x] Compilar pelo NetBeans e executar pelo JAR, verificando que o mapa está incluído.
- [ ] Testar o fluxo de nome e dificuldades, bem como entradas vazias ou inválidas.
- [ ] Cronometrar os cinco segundos das bombas e testar múltiplas bombas simultâneas.
- [x] Pausar no meio do fusível, esperar e confirmar a contagem restante ao continuar.
- [ ] Confirmar movimentos automáticos e os comportamentos dos três inimigos.
- [ ] Testar colisões, fogo, armadilha, cadeia de explosões, coleta de itens e limite de bombas.
- [x] Testar as três dicas, uma quarta tentativa e coordenadas fora do mapa.
- [ ] Testar DEBUG, perda de vida, derrota, reinício do mesmo mapa e retorno ao início.
- [x] Completar uma partida automatizada até a vitória em cada dificuldade, com relógios e threads reais, usando comandos normais. A dupla ainda deve jogar manualmente para ensaiar.
- [x] Salvar com bombas ativas, fechar, carregar e confirmar posições e fusíveis.
- [x] Repetir reinício, pausa e carregamento para detectar threads antigas ou duplicadas.
- [x] Conferir atualização e ordenação dos dez melhores após reabrir o programa.
- [x] Corrigir falhas encontradas e repetir os testes afetados.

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
- [x] Atualizar README e este planejamento com o estado final.
- [ ] Conferir os commits e integrar a versão validada à branch de entrega.
- [ ] Preparar código-fonte compilável, recursos necessários e relatório no formato solicitado.
- [ ] Abrir o pacote de entrega em outra pasta e testar a compilação e execução.
- [ ] Conferir que arquivos locais de IDE, partidas de teste e temporários ficaram fora do pacote.
- [ ] Enviar os arquivos no e-Aula e verificar o registro de envio antes das 23h59.
- [ ] Guardar uma cópia do pacote efetivamente enviado e do identificador do commit correspondente.

A entrega estará concluída após a confirmação de envio no e-Aula. A apresentação obrigatória deverá ser realizada no horário marcado.

## Registro da verificação — 08/12/2026

- Integrados os commits do colaborador `8457395` e `8073e86`, preservando as threads individuais dos inimigos e os recursos gráficos.
- Implementados os itens das seções 2 a 5. As marcações indicam implementação conferida por leitura, testes controlados ou uso da interface; a seção 6 registra separadamente a validação completa ainda necessária.
- Compilação JDK 22/Ant aprovada. JAR aberto: menu e ranking vazio, configuração, tabuleiro, pausa por Espaço mesmo com foco em botão, DEBUG, dica, derrota, retorno ao menu, salvar e carregar em pausa.
- Testes controlados aprovados: fusível de 5 s, congelamento/retomada, dano de fogo, paredes/caixotes, cadeia, armadilhas por contato e explosão, coleta dos itens, velocidades, perseguição em linha, limite de bombas/dicas, coordenadas inválidas, serialização, reinícios e encerramento das threads.
- Salvamento binário da versão anterior carregado e fusível em turnos convertido para milissegundos.
- Vitórias das duas dificuldades e ranking com 12 resultados, limite de 10, ordem e ausência de duplicação verificados em cenários controlados. Ainda é necessário jogar até vencer normalmente nas duas dificuldades.
- Não foram enviados arquivos ao e-Aula. Relatório, diagrama atualizado, apresentação e conferência final pela dupla continuam pendentes.
- Manter um único mapa-base é uma escolha expressa da Mariana. Confirmar com o professor a interpretação da exigência de diferentes mapas.

- Compilação adicional aprovada em outra pasta contendo apenas fontes, recursos e configuração compartilhada do Ant/NetBeans; mapa e imagens conferidos dentro do JAR.


## Ajuste do fluxo de saída — 08/12/2026

- [x] Apresentar Salvar e sair, Reiniciar Jogo, Novo Jogo e Continuar durante a partida.
- [x] Pedir confirmação ao usar Sair ou fechar a janela inicial; oferecer salvar quando existe uma partida disponível.
- [x] Manter no menu a partida interrompida ao escolher Novo Jogo, permitindo salvá-la antes de encerrar o programa.
- [x] Verificar pela interface: cancelar a saída, reiniciar com o mesmo mapa e tempo zerado, voltar ao menu, fechar pela janela e salvar antes de encerrar.
- [x] Ler o arquivo gravado pelo novo fluxo e conferir nome, vidas e pausa.
- [x] Compilar novamente com JDK 22 e Ant.

As partidas automatizadas completas foram concluídas conforme o registro abaixo. Continuam pendentes o ensaio manual pela dupla e a conferência da interpretação dos mapas com o professor.

## Validação final para integração — 08/12/2026

- [x] Atualizar as referências do GitHub e confirmar que `teste` contém a `main` remota, preservando as alterações do colaborador.
- [x] Repetir os testes controlados de regras, pausa, salvamento, dicas, encerramento das threads e ranking em uma pasta vazia: aprovados.
- [x] Executar Clean and Build no NetBeans 22, na pasta `boomberman2.0`: BUILD SUCCESSFUL, 28 fontes compilados e JAR gerado.
- [x] Concluir partidas automatizadas completas com semente 12345. Fácil: vitória aos 149 s, três vidas, 258 comandos e 49 bombas. Difícil: vitória aos 154 s, duas vidas, 310 comandos e 53 bombas.
- O jogador automático somente leu o modelo para planejar e usou `Partida.agir` para jogar; não alterou entidades, vidas, relógios ou threads. Esses resultados verificam partidas completas do modelo em tempo real e não equivalem a duas partidas humanas pela interface.
- A compilação limpa da IDE removeu a pasta temporária de verificação durante essas partidas. Isso impediu salvar os arquivos de evidência após as vitórias; o teste separado de salvamento/carregamento passou.
- O relatório e os diagramas foram atualizados no documento compartilhado. A dupla deve revisar a versão final, apresentar o código e enviar os arquivos no e-Aula.
