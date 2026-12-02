# Conclusão

Chegando ao fim das quatro sprints, o projeto foi finalizado com o fluxo central de busca de pontos de coleta, controle de lotes, atualização de ciclo de vida, histórico com filtros, avaliações e relatório de balanço de massa em PDF. Abaixo estão os gargalos reais que enfrentamos no caminho e o que mudaria em uma próxima execução.

---

## Dificuldades encontradas

### 1. O tempo até o projeto tomar forma
A maior trava aconteceu no começo. Enquanto a base técnica não estava firme — JavaFX inicializando junto com Spring Boot, PostgreSQL conectado e entidades principais modeladas —, era difícil quebrar e distribuir várias tarefas de funcionalidade em paralelo. Isso explica o ritmo mais lento da Sprint 2, o transbordo da `SCRUM-11` e o acúmulo de 36 *story points* na Sprint 4.

### 2. Problemas técnicos e de integração no código
Olhando para o histórico de commits do repositório, os principais atritos técnicos resolvidos ao longo do projeto foram:

* **Build e versão do Java:** ajustamos incompatibilidades iniciais de linguagem (tentativa com DTOs em `record` frente ao Java 8 até firmar o projeto no Java 17) e um plugin Maven duplicado no `pom.xml`.
* **Integração entre JavaFX e Spring:** ligar os controllers `.fxml` ao contexto de injeção de dependência do Spring deu trabalho em pontos específicos — foi preciso restaurar o fluxo de navegação após o login da empresa, corrigir o arquivo FXML de login e ajustar a injeção do `LoteResiduoService`.
* **Dados iniciais e configuração de ambiente:** corrigimos um erro na senha gerada pelo `DataLoader` para o login de demonstração e tiramos as credenciais do PostgreSQL do código para usar variáveis de ambiente.
* **Refatorações de regra de negócio no meio do caminho:** o sistema de avaliação precisou ser refatorado para vincular o autor pelo `userId` em vez do `username`, e o controle de recepção recebeu restrição explícita para aparecer apenas em contas de empresa.
* **Conflitos de merge na reta final:** com quatro pessoas mexendo no repositório ao mesmo tempo para fechar a Sprint 4, surgiram conflitos de merge que pediram rodadas extras de correção antes da estabilização final.

---

## Lições aprendidas

### O que funcionou bem
* **Separar domínio, DTOs e serviços:** isolar regras como a transição do `StatusLote` e os cálculos do `BalancoMassaService` evitou que ajustes de tela quebrassem a lógica de negócio.
* **Testes com H2 em memória:** poder rodar os testes automatizados sem depender de um PostgreSQL local ligado deu confiança para mexer nos filtros, na API e nos controllers perto da entrega.
* **Comunicação rápida no grupo:** mesmo sem reuniões longas todo dia, usar mensagens para a daily e combinar presencial + mensagem nas reviews manteve o time alinhado sobre quem estava travado em quê.

### O que seria feito diferente
* **Fechar um esqueleto mínimo rodando na Sprint 1:** antes de tentar abrir várias histórias, garantir logo na primeira semana uma tela simples abrindo, batendo num endpoint e gravando no banco. Isso antecipa os erros de ambiente e libera as tarefas de funcionalidade mais cedo.
* **Quebrar histórias grandes e atualizar o Jira em tempo real:** histórias de 13 pontos escondem muito trabalho dentro de um cartão só. Dividir em entregas menores e mover os cartões conforme os commits sobem evitaria gráficos de burndown parados até o último dia da sprint.
* **Integrar código com mais frequência:** fazer merges menores a cada funcionalidade pronta, em vez de juntar várias alterações grandes no fechamento da sprint, reduziria bastante os conflitos no Git.
* **Antecipar entregas independentes de documento:** as duas histórias que ficaram de fora (`SCRUM-12` e `SCRUM-18`) dependiam de geração de PDF, algo que já existia via OpenPDF no balanço de massa. Se pelo menos uma delas tivesse sido puxada mais cedo em paralelo, o escopo inicial teria fechado ainda mais perto dos 100%.
