# Gestão do Projeto

Aqui está como o grupo organizou o trabalho com Scrum, a função de cada membro, os insights de cada sprint e as mudanças entre o planejamento inicial e a entrega final.

---

## Metodologia

Seguimos o **Scrum** adaptado ao calendário da disciplina de Processo de Desenvolvimento de Software (PDS). O backlog, as estimativas e os quadros das sprints ficaram no **Jira**, enquanto o código e o controle de versões ficaram no **GitHub**.

Ao final de cada etapa prevista no cronograma, o grupo registrava o planejamento e o resultado da sprint em vídeos curtos (de até 3 minutos) enviados pelo Microsoft Teams, mostrando o backlog, o Scrum Board, o status das histórias e o sistema rodando.

---

## Papéis da equipe

| Integrante | Papel no Scrum | Atuação na prática |
| :--- | :--- | :--- |
| **Schumacher** | Product Owner (PO) | Definição e priorização do backlog, escrita da maior parte das histórias no Jira e validação das entregas. Também ajudou na codificação e na integração entre camadas na reta final. |
| **Pietro** | Scrum Master | Acompanhamento das sprints, condução das cerimônias, alinhamento do time e atualização do quadro. Também atuou diretamente no código das telas e regras de recepção e avaliação. |
| **Gianluca** | Desenvolvedor | Implementação de entidades, API, interface JavaFX (perfis, busca por proximidade e avaliação) e testes automatizados. |
| **João** | Desenvolvedor | Implementação de interfaces JavaFX, serviços e controller do balanço de massa, exportação de PDF e refatorações de configuração. |

---

## Cerimônias e rotina do grupo

As cerimônias aconteceram no ritmo do cronograma da disciplina, sem formalidade exagerada:

* **Kick-off e Workshop de Requisitos (26/10):** criação do projeto e da equipe no Jira e alinhamento inicial dos requisitos com a professora. Antes disso, até **16/10**, o grupo já havia entregue a definição da equipe e do tema.
* **Sprint Planning:** feita no início de cada sprint via mensagens no grupo para escolher as histórias do ciclo, quebrar em tarefas e atribuir a pontuação em *story points*.
* **Daily Scrum:** acompanhamentos rápidos por mensagens no grupo para alinhar o que estava em andamento e quem precisava de apoio para destravar alguma entrega.
* **Sprint Review:** discutida através de mensagens e encontros presenciais ao final de cada sprint, acompanhada da gravação do sistema funcionando e da revisão do board no Jira.
* **Sprint Retrospective:** também combinando conversas por mensagem e presencialmente para ajustar divisão de tarefas e ritmo de entrega para a sprint seguinte.

---

## Números do projeto

* **Data de kick-off:** 26/10/2026
* **Total de sprints:** 4 sprints (entre 28/10 e 30/11, com entrega final em 02/12)
* **Total de *story points* concluídos nas histórias estimadas:** 65 pontos (somando as Sprints 2, 3 e 4)

### Resumo por sprint

| Sprint | Período (cronograma / Jira) | Comprometido | Entregue | Histórias concluídas |
| :--- | :--- | :---: | :---: | :--- |
| **Sprint 1** | 28/10 a 02/11 *(30/10 a 02/11 no Jira)* | — | — | `SCRUM-5` (ajustes iniciais, sem pontuação) |
| **Sprint 2** | 04/11 a 11/11 *(Planning 03/11, Review 12/11)* | 16 pts | 8 pts | `SCRUM-14` (perfil da empresa) |
| **Sprint 3** | 14/11 a 22/11 *(Planning 13/11, Review 23/11)* | 21 pts | 21 pts | `SCRUM-11` (recepção de lotes) e `SCRUM-13` (perfil do usuário) |
| **Sprint 4** | 25/11 a 29/11 *(24/11 a 30/11 no Jira)* | 36 pts | 36 pts | `SCRUM-15`, `SCRUM-16`, `SCRUM-17`, `SCRUM-43` e `SCRUM-44` |

### Gráficos de Burndown e acompanhamento

![Burndown Sprint 1](images/jira-burndown-sprint-1.png)

![Itens concluídos na Sprint 1](images/jira-relatorio-sprint-1.png)

Na **Sprint 1**, a linha permanece em zero porque o único item da sprint (`SCRUM-5` — ajustes iniciais do projeto) não recebeu estimativa numérica em *story points*. O foco foi montar o repositório, definir a stack e cadastrar o backlog.

![Burndown Sprint 2](images/jira-burndown-sprint-2.png)

![Mudanças de escopo na Sprint 2](images/jira-relatorio-sprint-2-escopo.jpg)

![Itens da Sprint 2](images/jira-relatorio-sprint-2-itens.png)

Na **Sprint 2**, houve alteração de escopo no dia 03/11: entraram `SCRUM-11` (8 pts) e `SCRUM-14` (8 pts), enquanto `SCRUM-13` (13 pts) chegou a ser adicionada e retirada no mesmo dia, fechando 16 pontos planejados. Metade desse valor caiu na entrega de `SCRUM-14`, e os outros 8 pontos ficaram abertos ao fim da janela prevista.

![Burndown Sprint 3](images/jira-burndown-sprint-3.png)

![Itens concluídos na Sprint 3](images/jira-relatorio-sprint-3.png)

Na **Sprint 3**, o gráfico mostra uma linha reta em 21 pontos até o fechamento no dia 23/11. Na prática, o código foi sendo empurrado para o repositório ao longo da semana, mas a conclusão oficial dos cartões no Jira aconteceu toda no encerramento da sprint.

![Burndown Sprint 4](images/jira-burndown-sprint-4.png)

![Itens concluídos na Sprint 4](images/jira-relatorio-sprint-4.jpg)

Na **Sprint 4**, a carga foi a maior do projeto (36 pontos). O ritmo de baixa aparece em degraus nos últimos dias — caindo de 36 para 28 e 23 em 28/11, depois para 10 e 5 em 29/11, até zerar após o término planejado. Foi a sprint em que o time mais trabalhou em paralelo para fechar as telas e a API juntas.

---

## Transbordos de tarefas

Houve **um transbordo claro de história** entre sprints:

* **`SCRUM-11`** (*registro de recepção dos lotes de resíduos pela empresa*, 8 pontos) foi planejada para a **Sprint 2**, apareceu como item incompleto no fechamento dela e seguiu para a **Sprint 3**, onde foi concluída.
* **`SCRUM-13`** (*página de perfil do usuário*, 13 pontos) chegou a entrar e sair do escopo da Sprint 2 no próprio dia 03/11, sendo assumida de fato e entregue na **Sprint 3**.

Esse atraso no início aconteceu porque o projeto levou tempo para ganhar corpo. Antes de acelerar nas histórias de negócio, o grupo precisou estabilizar a base técnica — fazer o JavaFX conversar com o Spring Boot, estruturar o banco no PostgreSQL e fechar as entidades centrais. Quando essa fundação parou de ser um problema, a vazão aumentou nas Sprints 3 e 4.

---

## Backlog inicial vs. backlog final

![Backlog inicial no Jira](images/jira-backlog-inicial.png)

![Backlog final no Jira](images/jira-backlog-final.jpg)

O planejamento inicial não foi executado 100%, mas **o núcleo funcional do sistema foi entregue**.

Entre 30/10 e 02/11, o grupo montou o backlog inicial com 8 histórias ligadas a perfis, busca de pontos de coleta, recepção de lotes, avaliação, balanço de massa e emissão de documentos (`SCRUM-11` a `SCRUM-18`, somando 68 *story points*). Mais adiante, em 24/11, foram adicionadas as histórias `SCRUM-43` e `SCRUM-44` para cobrir a atualização do ciclo de vida dos lotes e o acompanhamento com filtros no histórico do usuário (e `SCRUM-15` passou de 8 para 13 pontos).

No fechamento da Sprint 4:
* **Entregues:** todas as histórias de fluxo principal — perfis de usuário e empresa (`SCRUM-13`, `SCRUM-14`), busca de pontos de coleta próximos (`SCRUM-15`), recepção e transição de status dos lotes (`SCRUM-11`, `SCRUM-43`), acompanhamento e filtro de histórico (`SCRUM-44`), avaliação de centros (`SCRUM-17`) e relatório de balanço de massa com exportação em PDF (`SCRUM-16`), além da tarefa inicial `SCRUM-5`.
* **Não entregues:** `SCRUM-12` (emissão do Certificado de Destinação Final — CDF) e `SCRUM-18` (exportação de documento comprovativo do descarte do usuário). Ambas ficaram em `To Do` desde 02/11 porque o time priorizou fechar primeiro os 36 pontos de funcionalidades centrais e testes na Sprint 4, e não sobrou janela segura para implementar esses dois documentos antes da entrega final.
