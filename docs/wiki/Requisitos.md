# Requisitos

Esta página reúne as histórias de usuário planejadas no Jira e os requisitos não-funcionais atendidos pelo sistema.

---

## Histórias do projeto

De 9 histórias acompanhadas no quadro final do Jira, **7 foram entregues** e **2 ficaram sem entrega**.

| ID | História de Usuário | Pontos | Responsável | Sprint | Status |
| :--- | :--- | :---: | :--- | :---: | :--- |
| `SCRUM-11` | Como empresa, eu gostaria de registrar a recepção dos lotes de resíduos para manter o controle de inventário e o balanço de massa. | 8 | — | Sprint 3 *(transbordou da Sprint 2)* | **Entregue** |
| `SCRUM-13` | Como usuário, eu gostaria de ter uma página onde posso ver meu perfil. | 13 | — | Sprint 3 | **Entregue** |
| `SCRUM-15` | Como usuário, eu gostaria de localizar pontos de coleta autorizados próximos e acessar seus perfis. | 13 | Gianluca | Sprint 4 | **Entregue** |
| `SCRUM-16` | Como empresa, eu gostaria de emitir relatórios de balanço de massa e controle de inventário de sucatas para auditar as entradas, perdas e saídas de materiais. | 5 | João | Sprint 4 | **Entregue** |
| `SCRUM-17` | Como usuário, eu gostaria de avaliar e deixar uma nota para o centro de coleta visitado, para que outros usuários identifiquem os locais mais organizados e confiáveis. | 5 | Pietro | Sprint 4 | **Entregue** |
| `SCRUM-43` | Como empresa, eu gostaria de atualizar o status dos lotes recebidos (`Em Estoque → Em Processamento → Destinado`), para controlar o ciclo de vida das sucatas e manter o inventário e o balanço de massa precisos. | 8 | Schumacher | Sprint 4 | **Entregue** |
| `SCRUM-44` | Como usuário, eu gostaria de acompanhar o status de destinação (`Em Estoque`, `Em Processamento`, `Destinado`) e filtrar meu histórico de descartes por categoria ou período, para ter transparência sobre o destino dos meus resíduos. | 5 | Schumacher | Sprint 4 | **Entregue** |
| `SCRUM-12` | Como empresa, eu gostaria de emitir um Certificado de Destinação Final (CDF). | — | — | — | **Não entregue** |
| `SCRUM-18` | Como usuário, eu gostaria de exportar um documento comprovativo do meu descarte efetuado. | — | — | — | **Não entregue** |

> **Observações sobre o backlog:**
> * Além das 9 histórias da tabela acima, o projeto contou com `SCRUM-5` (*Ajustes Iniciais Do Projeto*, sem pontuação, entregue na Sprint 1) e `SCRUM-14` (*Como empresa, eu gostaria de ter uma página onde posso ver meu perfil*, 8 pontos, atribuída a Gianluca e entregue na Sprint 2).

---

## Requisitos não-funcionais

Os requisitos abaixo refletem o que foi definido e implementado na aplicação:

* **Tecnologia e execução local:** o sistema roda em **Java 17**, combinando interface desktop em **JavaFX 17** com backend **Spring Boot (4.x)** e orientação a objetos no domínio e nos serviços. O Maven Wrapper (`mvnw` / `mvnw.cmd`) fica no repositório para padronizar compilação e execução em Windows, Linux ou macOS.
* **Persistência e modelagem relacional:** os dados de usuários, empresas, lotes de resíduos e avaliações são armazenados no **PostgreSQL** via Spring Data JPA e Hibernate (`ddl-auto: update`).
* **Configuração externalizada:** endereço, porta, nome do banco, usuário, senha e URL base da API podem ser definidos por variáveis de ambiente (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `APP_API_BASE_URL`), evitando credenciais fixas no código.
* **Validação e tratamento padronizado de erros:** os dados enviados à API passam por validação declarativa (`jakarta.validation`), e falhas de validação, tipo de parâmetro ou corpo malformado retornam respostas padronizadas pelo `GlobalExceptionHandler`.
* **Integridade de estado e permissões de fluxo:** a transição de status dos lotes segue ordem estrita no domínio (`EM_ESTOQUE → EM_PROCESSAMENTO → DESTINADO`), bloqueando saltos ou retornos inválidos. A ação de registro e controle de recepção na interface fica restrita a contas do tipo empresa.
* **Exportação de documentos:** o relatório de balanço de massa é gerado diretamente em formato **PDF** no backend usando a biblioteca **OpenPDF**, pronto para download pela tela da empresa.
* **Testabilidade:** a suíte automatizada usa **H2 em memória** configurado em modo de compatibilidade com PostgreSQL (`MODE=PostgreSQL`), permitindo rodar testes unitários, de repositório, de controller e de integração sem depender de um banco externo rodando.
