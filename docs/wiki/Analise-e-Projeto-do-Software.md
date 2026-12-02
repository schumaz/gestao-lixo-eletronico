# Análise e Projeto do Software

Esta página explica como o sistema foi estruturado por dentro, como os módulos conversam entre si e quais escolhas de projeto sustentam o código.

---

## Projeto Arquitetural

![Modelagem Arquitetural](images/modelagem-arquitetural-camadas.jpg)

O sistema segue uma **arquitetura híbrida em camadas**, rodando a interface desktop JavaFX e o backend Spring Boot dentro do mesmo processo Java.

O ponto de entrada é a classe `MainLauncher`, que dispara `LixoEletronicoApplication` para contornar a checagem modular do JavaFX no Java 17. A partir daí, o ciclo de vida segue três etapas:

1. **Inicialização do backend (`init`):** o JavaFX sobe primeiro o contexto do Spring Boot (`SpringApplicationBuilder`). Nesse passo entram no ar o servidor web embarcado na porta `8080`, os serviços de negócio, os repositórios JPA conectados ao PostgreSQL e o `DataLoader` com dados iniciais.
2. **Carga da interface (`start`):** o `FXMLLoader` abre a tela inicial (`/fxml/login.fxml`) usando `springContext::getBean` como fábrica de controllers. Assim, cada tela JavaFX já nasce conectada aos beans gerenciados pelo Spring.
3. **Comunicação e persistência:** os controllers de tela acessam os dados por duas vias — consumindo diretamente os serviços injetados (como em login, perfis, busca de empresas, avaliação e balanço de massa) ou via HTTP local usando o `LoteResiduoApiClient` (`RestClient`), que conversa com os endpoints REST em `/api/empresas/{empresaId}/lotes`. No fim da linha, o Spring Data JPA persiste tudo no PostgreSQL.

Essa organização divide a aplicação em quatro camadas claras:

* **Apresentação (JavaFX + FXML):** telas `.fxml` e seus controllers de interface.
* **Comunicação / Exposição (REST e Client HTTP):** endpoints `@RestController` para entrada padronizada e cliente HTTP tipado (`LoteResiduoApiClient`) para consumo da API local.
* **Negócio (`service`):** regras de transição de status, cálculos de balanço de massa, geração de PDF, validações e orquestração transacional.
* **Persistência (`repository` e `model`):** entidades JPA, objetos embutidos (`@Embedded`) e repositórios Spring Data.

---

## Projeto de Componentes

[INSERIR GRAFICO AQUI (DIAGRAMA DE COMPONENTES / PACOTES)]

Todo o código Java fica sob o pacote base `com.residuos.lixoeletronico`, dividido em sete pacotes principais:

* **`config`:** mantém a sessão do usuário autenticado na aplicação desktop (`UserSession`), a configuração do cliente HTTP (`ApiClientConfig`), regras de CORS (`WebConfig`) e a carga inicial de dados para demonstração (`DataLoader`).
* **`controller`:** reúne dois tipos de controladores:
  * *Controllers JavaFX:* `LoginController`, `CadastroController`, `PaginaInicialController`, `PerfilUsuarioController`, `PerfilEmpresaController`, `RegistroRecepcaoController`, `AvaliarCentroController` e `BalancoMassaJavaFxController`.
  * *Controllers REST:* `StatusController`, `UsuarioController`, `EmpresaController`, `LoteResiduoController`, `AvaliacaoController` e `BalancoMassaController`, além do `GlobalExceptionHandler` para padronizar respostas de erro.
* **`client`:** concentra `LoteResiduoApiClient` e `ApiClientException`, traduzindo erros HTTP e falhas de conexão em mensagens tratáveis pela interface gráfica.
* **`service`:** concentra a lógica de negócio em `UsuarioService`, `EmpresaService`, `LoteResiduoService`, `AvaliacaoService`, `BalancoMassaService` e `BalancoMassaRelatorioService` (que gera o PDF via OpenPDF).
* **`repository`:** interfaces `UsuarioRepository`, `EmpresaRepository`, `LoteResiduoRepository` e `AvaliacaoRepository` estendendo Spring Data JPA (com `JpaSpecificationExecutor` onde há filtros dinâmicos).
* **`model` e `model.enums`:** entidades principais (`Usuario`, `Empresa`, `LoteResiduo`, `Avaliacao`), tipos embutidos (`Endereco`, `Contato`, `HorarioFuncionamento`) e enumerações (`CategoriaMaterial`, `StatusLote`, `UrgenciaDescarte`).
* **`dto`:** objetos de entrada, saída e mapeadores separados por domínio (`usuario`, `empresa`, `lote`, `avaliacao`, `balanco`) e `ApiErrorResponse`.

### Modelo de domínio

![Modelo de Domínio](images/diagrama-de-classes.jpeg)

No banco e no domínio, as quatro entidades centrais se relacionam assim:

* `Usuario` e `Empresa` armazenam seus dados de acesso e endereço (`Endereco` embutido; `Empresa` também embute `Contato`, lista de `HorarioFuncionamento` e conjunto de `CategoriaMaterial` aceitos).
* `LoteResiduo` pertence obrigatoriamente a uma `Empresa` (`@ManyToOne`) e pode ser vinculado a um `Usuario`, registrando data de recepção, categoria, tipo do resíduo, peso em kg, urgência e `StatusLote`.
* `Avaliacao` liga `Empresa` e `Usuario` com nota e comentário, garantindo no banco uma avaliação única por par empresa/usuário (`uk_avaliacao_empresa_usuario`).

---

## Propriedades de projeto

Algumas decisões estruturais aparecem direto no código e evitam acoplamento entre tela, regra de negócio e banco.

### 1. Injeção de dependência do Spring nas telas JavaFX

Por padrão, o `FXMLLoader` cria os controllers por conta própria usando construtor vazio, o que isolaria as telas dos serviços do backend. Em `LixoEletronicoApplication.java`, passamos a fábrica de beans do Spring para o carregador:

```java
FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));

// Delega ao Spring a criação das instâncias dos Controllers do FXML
fxmlLoader.setControllerFactory(springContext::getBean);
```

Com essa única linha repetida na navegação entre telas, qualquer controller JavaFX recebe `UserSession`, serviços e clientes HTTP via construtor, sem gambiarras com singletons estáticos.

### 2. Regra de transição encapsulada no próprio domínio

A progressão do ciclo de vida de um lote (`EM_ESTOQUE → EM_PROCESSAMENTO → DESTINADO`) não fica espalhada em `if/else` de tela. O próprio enum `StatusLote` define quais avanços são válidos, e o `LoteResiduoService` apenas cobra essa regra antes de salvar:

```java
// StatusLote.java
public boolean podeTransicionarPara(StatusLote novoStatus) {
    if (novoStatus == null) {
        return false;
    }
    return switch (this) {
        case EM_ESTOQUE -> novoStatus == EM_PROCESSAMENTO;
        case EM_PROCESSAMENTO -> novoStatus == DESTINADO;
        case DESTINADO -> false;
    };
}
```

```java
// LoteResiduoService.java
if (statusAtual == null || !statusAtual.podeTransicionarPara(novoStatus)) {
    throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Transição de status inválida de " + statusAtual + " para " + novoStatus +
        ". Fluxo permitido: EM_ESTOQUE -> EM_PROCESSAMENTO -> DESTINADO."
    );
}
```

Se alguém tentar pular etapas ou voltar um lote já destinado, a regra barra na camada de negócio e devolve HTTP `409 Conflict`.

### 3. Isolamento entre API e entidades JPA com DTOs e Mappers

Os endpoints e o cliente HTTP não recebem nem retornam entidades `@Entity` diretamente. Cada domínio converte os dados de entrada e saída por meio de DTOs e mappers dedicados, como no `LoteResiduoMapper`:

```java
public static LoteResiduo toEntity(LoteResiduoCreateRequest request, Empresa empresa) {
    if (request == null) {
        return null;
    }

    return new LoteResiduo(
        empresa,
        trimOrNull(request.nomeUsuario()),
        trimOrNull(request.contatoUsuario()),
        request.dataRecepcao(),
        request.categoriaMaterial(),
        trimOrNull(request.tipoResiduo()),
        request.pesoKg(),
        request.urgenciaDescarte()
    );
}
```

Isso impede que campos internos (como senha ou coleções `LAZY` do Hibernate) vazem para fora da camada de serviço.

### 4. Tratamento centralizado de exceções

Em vez de repetir blocos `try/catch` em cada controller REST, o `GlobalExceptionHandler` (`@RestControllerAdvice`) intercepta erros de validação (`MethodArgumentNotValidException`), tipos inválidos de parâmetro, JSON malformado e `ResponseStatusException`, devolvendo sempre o mesmo formato `ApiErrorResponse` para quem consome a API.
