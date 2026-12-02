# Gestão de Lixo Eletrônico

![Logo do Sistema Gestão de Lixo Eletrônico](images/logo.png)

Sistema desktop desenvolvido para a disciplina de **Processo de Desenvolvimento de Software (PDS)**, do curso de Bacharelado em Sistemas de Informação da Universidade Federal de Uberlândia (UFU).

**Equipe:** Gianluca Justino Agostinho, João Victor Barbosa Marques, Pietro Alvez Zanotim e Schumacher Itagiba Gonçalves.

---

## O que é o sistema

O **Gestão de Lixo Eletrônico** conecta pessoas que precisam descartar equipamentos eletrônicos a centros de coleta autorizados e dá às empresas receptoras um controle direto sobre os lotes recebidos.

A aplicação roda em Java 17 com interface gráfica em JavaFX integrada a um backend Spring Boot e banco PostgreSQL. O sistema atende dois perfis de acesso:

* **Usuário (cidadão):** encontra pontos de coleta próximos filtrando por nome, bairro, cidade ou CEP, consulta endereço, contatos e horários de funcionamento das empresas, acompanha o histórico dos seus descartes com filtro por categoria e período, visualiza o status de cada entrega e avalia os centros visitados com nota e comentário.
* **Empresa (ponto de coleta):** mantém seu perfil atualizado, registra o recebimento de novos lotes informando categoria do material, peso e urgência, atualiza o estágio de cada lote ao longo do ciclo de vida (`Em Estoque` → `Em Processamento` → `Destinado`) e consulta relatórios de balanço de massa e inventário com exportação em PDF.

---

## Por que escolhemos esse tema

Descartar eletrônicos do jeito certo ainda gera atrito na ponta. Pilhas, baterias, lâmpadas, cabos e placas têm materiais que contaminam solo e água se forem para o lixo comum, e quem tem consciência disso, muitas vezes, trava na pergunta básica: onde levar e o que acontece com o material depois?

Do outro lado, quem recebe precisa prestar contas do volume movimentado. Sem registro por lote, fica difícil saber quanto entrou em estoque, quanto está sendo triado e quanto já recebeu destinação final.

Este software foi desenvolvido para ajudar no descarte eficiente de lixo eletrônico sem afetar negativamente o meio ambiente. A ideia central é juntar os dois lados no mesmo fluxo: facilitar a busca e a transparência para quem entrega o resíduo, e organizar o controle de entrada e balanço de massa para o ponto de coleta.

---

## Telas do sistema

Abaixo estão os principais fluxos da interface desktop (telas em JavaFX):

### Acesso e página inicial

![Tela de Login](images/tela-login.png)

![Tela de Cadastro](images/tela-cadastro.png)

![Página Inicial - Busca de Pontos de Coleta](images/tela-pagina-inicial.png)

### Fluxo do usuário

![Perfil do Usuário e Histórico de Descartes](images/tela-perfil-usuario.png)

![Perfil do Ponto de Coleta na Visão do Usuário](images/tela-empresa-visao-usuario.png)

![Avaliação de Centro de Coleta](images/tela-avaliar-centro.png)

### Fluxo da empresa

![Perfil da Empresa](images/tela-perfil-empresa.png)

![Registro de Recepção e Controle de Lotes](images/tela-registro-recepcao.png)

![Relatório de Balanço de Massa](images/tela-balanco-massa.png)

![Relatório de Balanço de Massa Exportado em PDF](images/balanco-massa-pdf.png)

---

## Navegação da documentação

* [Requisitos](Requisitos)
* [Gestão do Projeto](Gestao-do-Projeto)
* [Análise e Projeto do Software](Analise-e-Projeto-do-Software)
* [Conclusão](Conclusao)
