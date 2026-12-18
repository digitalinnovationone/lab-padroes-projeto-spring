# Explorando Padrões de Projetos na Prática com Java

API REST de cadastro de clientes construída com **Spring Boot** para demonstrar, na prática, padrões de projeto clássicos (GoF) aplicados com o Spring Framework.

Ao cadastrar um cliente, basta informar o **nome** e o **CEP**: a aplicação consulta a API pública do [ViaCEP](https://viacep.com.br), preenche o endereço completo automaticamente e salva tudo em um banco H2 em memória.

---

## Sumário

- [Propósito](#propósito)
- [Padrões de projeto aplicados](#padrões-de-projeto-aplicados)
- [Tecnologias](#tecnologias)
- [Como rodar o projeto](#como-rodar-o-projeto)
- [Testando pelo Swagger](#testando-pelo-swagger)
- [Endpoints](#endpoints)
- [Tratamento de erros](#tratamento-de-erros)
- [Melhorias implementadas](#melhorias-implementadas)
- [Estrutura do projeto](#estrutura-do-projeto)

---

## Propósito

Projeto desenvolvido no Lab **"Explorando Padrões de Projetos na Prática com Java"**, com o objetivo de mostrar como o Spring já oferece, de forma nativa, implementações de padrões de projeto conhecidos, e como eles ajudam a manter o código desacoplado, coeso e fácil de evoluir.

## Padrões de projeto aplicados

| Padrão | Onde | Como |
|---|---|---|
| **Singleton** | `ClienteServiceImpl`, repositórios e `ViaCepService` | Beans do Spring (`@Service`, `@Repository`, `@FeignClient`) são instâncias únicas injetadas com `@Autowired`. |
| **Strategy** | `ClienteService` / `ClienteServiceImpl` | A interface define o contrato e a implementação pode ser trocada sem alterar quem a utiliza. |
| **Repository** | `ClienteRepository` / `EnderecoRepository` | Spring Data JPA abstrai o acesso ao banco de dados. |
| **Facade** | `ClienteRestController` | Expõe uma API REST simples que esconde a complexidade das integrações (banco H2 + ViaCEP). |
| **DTO** | `ClienteRequest` | Separa o contrato de entrada da API da entidade persistida (veja [Melhorias](#melhorias-implementadas)). |

## Tecnologias

- Java 11+ (testado com JDK 11 e 21)
- Spring Boot 2.5.4
  - Spring Web
  - Spring Data JPA
- Spring Cloud OpenFeign (cliente HTTP do ViaCEP)
- H2 Database (banco em memória)
- springdoc-openapi (Swagger UI)
- Maven (via Maven Wrapper, não é preciso instalar)

## Como rodar o projeto

### Pré-requisitos

- **JDK 11 ou superior** instalado. Verifique com:
  ```bash
  java -version
  ```
- Acesso à internet (para baixar as dependências e consultar o ViaCEP).

### Pelo terminal

Na raiz do projeto:

**Windows (PowerShell / CMD)**
```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS**
```bash
./mvnw spring-boot:run
```

Na primeira execução o Maven baixa as dependências, o que pode levar alguns minutos. A aplicação está no ar quando aparecer no console:

```
Started Application in X seconds
```

Para parar, pressione `Ctrl + C`.

### Pela IDE (IntelliJ / Eclipse / VS Code)

Abra o projeto como projeto Maven e execute a classe:

```
src/main/java/one/digitalinnovation/gof/Application.java
```

### Porta

A aplicação sobe em **http://localhost:8080**. Para usar outra porta:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

> **Atenção:** o banco H2 é em memória. Todos os dados são apagados quando a aplicação é encerrada.

## Testando pelo Swagger

Com a aplicação rodando, acesse:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Documentação OpenAPI (JSON):** http://localhost:8080/v3/api-docs

No Swagger, abra um endpoint, clique em **Try it out**, preencha os campos e clique em **Execute**.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/clientes` | Lista todos os clientes |
| `GET` | `/clientes/{id}` | Busca um cliente pelo ID |
| `POST` | `/clientes` | Cadastra um cliente |
| `PUT` | `/clientes/{id}` | Atualiza nome e/ou CEP de um cliente |
| `DELETE` | `/clientes/{id}` | Remove um cliente |

### Corpo da requisição (POST e PUT)

```json
{
  "nome": "Maria",
  "cep": "01001000"
}
```

O CEP pode ser enviado com ou sem hífen (`01001000` ou `01001-000`).

### Resposta

```json
{
  "id": 1,
  "nome": "Maria",
  "endereco": {
    "cep": "01001-000",
    "logradouro": "Praça da Sé",
    "complemento": "lado ímpar",
    "bairro": "Sé",
    "localidade": "São Paulo",
    "uf": "SP",
    "ibge": "3550308",
    "gia": "1004",
    "ddd": "11",
    "siafi": "7107"
  }
}
```

### Exemplo com cURL

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome": "Maria", "cep": "01001000"}'
```

## Tratamento de erros

Todos os erros retornam um corpo padronizado, com mensagem em português pensada para o usuário final:

```json
{
  "timestamp": "2026-12-18T14:23:59",
  "status": 404,
  "erro": "Not Found",
  "mensagem": "O CEP '99999-999' não foi encontrado. Verifique se o número está correto.",
  "caminho": "/clientes"
}
```

| Situação | Status | Mensagem |
|---|---|---|
| `nome` ou `cep` não informado | 400 | O campo 'nome' é obrigatório. / O campo 'cep' é obrigatório. |
| CEP com formato inválido (ex.: `123abc`) | 400 | O CEP '123abc' é inválido. Informe 8 dígitos numéricos, ex.: 01001000 ou 01001-000. |
| JSON malformado ou corpo ausente | 400 | O corpo da requisição está ausente ou não é um JSON válido. Verifique o formato dos dados enviados. |
| ID não numérico (ex.: `/clientes/abc`) | 400 | O valor 'abc' não é válido para o parâmetro 'id'. Informe um número inteiro. |
| CEP inexistente | 404 | O CEP '99999-999' não foi encontrado. Verifique se o número está correto. |
| Cliente inexistente (GET, PUT, DELETE) | 404 | Cliente com ID 42 não encontrado. |
| Método HTTP não suportado na rota | 405 | O método PATCH não é suportado para esta rota. |
| ViaCEP fora do ar | 503 | Não foi possível consultar o CEP no momento, pois o serviço ViaCEP está indisponível. Tente novamente mais tarde. |
| Erro inesperado | 500 | Ocorreu um erro inesperado. Tente novamente mais tarde. |

Nos erros 500 e 503 o detalhe técnico (stack trace) é registrado apenas no log da aplicação, nunca exposto ao cliente da API.

## Melhorias implementadas

Em relação à versão original do lab, foram feitas as seguintes melhorias:

### 1. DTO de entrada (`ClienteRequest`)

Antes, os endpoints `POST` e `PUT` recebiam a entidade JPA `Cliente` diretamente, o que obrigava a enviar o endereço como objeto (`"endereco": { "cep": "..." }`) e fazia o Swagger exibir campos que o usuário não deve preencher (`id`, `logradouro`, `bairro` etc.).

Agora a entrada é feita pelo DTO `ClienteRequest`, com apenas `nome` e `cep`:

- contrato da API simples e explícito;
- a entidade de banco não fica exposta e pode evoluir sem quebrar a API;
- impede que o usuário envie dados que devem vir do sistema (como `id` ou campos do endereço).

### 2. Tratamento global de erros

Criado o `GlobalExceptionHandler` (`@RestControllerAdvice`), que converte as exceções em respostas padronizadas (`ErroResposta`) com o status HTTP correto. Antes, entradas inválidas resultavam em **500 Internal Server Error**.

Exceções de domínio criadas:

- `RequisicaoInvalidaException` → 400
- `RecursoNaoEncontradoException` → 404
- `ServicoExternoIndisponivelException` → 503

### 3. Validação de CEP

- Valida que o CEP tem 8 dígitos antes de chamar o ViaCEP.
- Aceita CEP com ou sem hífen e o normaliza para o formato `00000-000`.
- Detecta CEP inexistente (o ViaCEP responde `200` com `{"erro": true}`) e retorna 404.
- Com a normalização, endereços já salvos são reaproveitados, evitando chamadas repetidas ao ViaCEP.

### 4. Correções de bugs

- **PUT criava um novo cliente** em vez de atualizar o existente (o ID não era aplicado). Agora o registro correto é atualizado.
- **PUT para ID inexistente** retornava `200` sem fazer nada. Agora retorna `404`.
- **GET e DELETE para ID inexistente** retornavam `500`. Agora retornam `404`.
- `POST` e `PUT` agora retornam o cliente salvo no banco, já com o `id` gerado.

### 5. Documentação no Swagger

- Exemplo de corpo do `POST` e `PUT` com apenas `nome` e `cep`, em branco para preenchimento.
- Descrição e exemplos dos campos no schema `ClienteRequest`.

## Estrutura do projeto

```
src/main/java/one/digitalinnovation/gof
├── Application.java                  # Classe principal (habilita Feign)
├── controller
│   └── ClienteRestController.java    # Facade: endpoints REST
├── dto
│   └── ClienteRequest.java           # DTO de entrada (nome + cep)
├── exception
│   ├── ErroResposta.java             # Corpo padrão de erro
│   ├── GlobalExceptionHandler.java   # Tratamento centralizado de erros
│   ├── RecursoNaoEncontradoException.java
│   ├── RequisicaoInvalidaException.java
│   └── ServicoExternoIndisponivelException.java
├── model
│   ├── Cliente.java                  # Entidade JPA
│   ├── ClienteRepository.java
│   ├── Endereco.java                 # Entidade JPA (espelha o JSON do ViaCEP)
│   └── EnderecoRepository.java
└── service
    ├── ClienteService.java           # Strategy: contrato
    ├── ViaCepService.java            # Cliente Feign do ViaCEP
    └── impl
        └── ClienteServiceImpl.java   # Strategy: implementação
```
