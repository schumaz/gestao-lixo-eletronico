# Gestão de Lixo Eletrônico

Aplicação para controle, rastreabilidade e balanço de massa no descarte e reciclagem de resíduos eletrônicos.

Projeto desenvolvido para a disciplina de **Processo de Desenvolvimento de Software (PDS)** — Sistemas de Informação, Universidade Federal de Uberlândia (UFU).

## Equipe

* Gianluca Justino Agostinho
* João Victor Barbosa Marques
* Pietro Alves Zanotim
* Schumacher Itagiba Gonçalves

## Tecnologias

* **Backend:** Java 17, Spring Boot 4.x (Web, Data JPA, Validation), Lombok
* **Banco de Dados:** PostgreSQL
* **Build:** Maven (Maven Wrapper incluído)

## Início Rápido

**Pré-requisitos:** Java 17+ e PostgreSQL rodando na porta `5432` com o banco `lixo_eletronico_db` criado (padrão `postgres`/`postgres`).

```powershell
# Windows
.\mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run
```

Valide a execução em `GET http://localhost:8080/api/status`.

> Guias completos de instalação, configuração de credenciais e arquitetura estarão na **Wiki do projeto**.
