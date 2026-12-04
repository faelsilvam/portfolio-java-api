# Portfolio Java API

[![Java CI](https://github.com/faelsilvam/portfolio-java-api/actions/workflows/ci.yml/badge.svg)](https://github.com/faelsilvam/portfolio-java-api/actions/workflows/ci.yml)

API REST para gerenciamento de livros, desenvolvida com Java 21 e Spring Boot. O projeto demonstra a construção de uma aplicação backend organizada em camadas, integração com banco de dados relacional, validação de dados, documentação OpenAPI e testes automatizados.

## Visão geral

A API permite cadastrar, consultar, atualizar e remover livros. Ela utiliza PostgreSQL como banco de dados principal e H2 em memória durante os testes automatizados.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 3.4.4 | Framework da aplicação |
| Spring Web | Criação dos endpoints REST |
| Spring Data JPA | Persistência e acesso a dados |
| PostgreSQL 16 | Banco de dados |
| Flyway | Versionamento e execução de migrations do banco |
| Bean Validation | Validação dos dados de entrada |
| springdoc-openapi / Swagger UI | Documentação interativa |
| JUnit 5 e Spring Boot Test | Testes automatizados |
| H2 | Banco em memória para testes |
| Maven | Gerenciamento de dependências e build |
| Docker e Docker Compose | Ambiente de execução |

## Funcionalidades

- CRUD completo de livros.\n- Paginação com metadados (página, tamanho, total de registros e páginas).\n- Filtros combináveis por título, autor, ISBN e disponibilidade.\n- Ordenação ascendente ou descendente por campos permitidos.
- Validação de título e autor obrigatórios.
- Limites de tamanho para título, autor e ISBN.
- Prevenção de cadastro de ISBN duplicado, inclusive quando duas requisições concorrentes tentam registrar o mesmo ISBN.
- Tratamento de violações de integridade do banco com resposta HTTP 409.
- Respostas HTTP adequadas para recursos inexistentes e conflitos.
- Documentação interativa dos endpoints.
- Testes automatizados executados pelo GitHub Actions a cada push na branch principal e em pull requests direcionados a ela.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/com/rafael/portfolio/
│   │   ├── PortfolioApiApplication.java
│   │   └── book/
│   │       ├── Book.java
│   │       ├── BookController.java
│   │       ├── BookRepository.java
│   │       ├── BookRequest.java
│   │       ├── BookResponse.java
│   │       └── BookService.java
│   └── resources/
│       └── application.yml
└── test/
    ├── java/com/rafael/portfolio/book/
    │   └── BookControllerTest.java
    └── resources/
        └── application-test.yml
```

## Como executar

### Opção 1 — Docker Compose (API + PostgreSQL)

Requisitos: Docker com Docker Compose.

Na raiz do repositório, execute:

```bash
docker compose up --build
```

O comando inicia o PostgreSQL e a API. O serviço da aplicação aguarda o banco ficar saudável antes de iniciar.

Para encerrar:

```bash
docker compose down
```

Para encerrar e também apagar os dados persistidos no volume do banco:

```bash
docker compose down -v
```

### Opção 2 — Executar com Maven

Requisitos: Java 21, Maven e Docker.

1. Inicie somente o PostgreSQL:

   ```bash
   docker compose up -d db
   ```

2. Execute a aplicação:

   ```bash
   mvn spring-boot:run
   ```

A aplicação utiliza, por padrão, as configurações locais do PostgreSQL definidas em `application.yml`. É possível sobrescrevê-las com as variáveis `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` e `PORT`.

## Documentação da API

Com a aplicação em execução:

- Swagger UI: [http://localhost:8080/docs](http://localhost:8080/docs)
- Especificação OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Endpoints

Todos os endpoints de livros utilizam o prefixo `/api/v1/books`.

| Método | Rota | Descrição | Resposta de sucesso |
|---|---|---|---|
| GET | `/api/v1/books` | Lista livros com paginação, filtros e ordenação | 200 OK |
| GET | `/api/v1/books/{id}` | Busca um livro por ID | 200 OK |
| POST | `/api/v1/books` | Cadastra um livro | 201 Created |
| PUT | `/api/v1/books/{id}` | Atualiza um livro | 200 OK |
| DELETE | `/api/v1/books/{id}` | Exclui um livro | 204 No Content |

### Listagem, paginação, filtros e ordenação

A listagem aceita os seguintes parâmetros:

| Parâmetro | Padrão | Descrição |
|---|---|---|
| `page` | `0` | Índice da página, começando em zero |
| `size` | `10` | Registros por página (máximo 100) |
| `sortBy` | `createdAt` | Campo: `title`, `author`, `createdAt` ou `available` |
| `direction` | `desc` | Direção: `asc` ou `desc` |
| `title` | — | Busca parcial, sem diferenciar maiúsculas/minúsculas |
| `author` | — | Busca parcial, sem diferenciar maiúsculas/minúsculas |
| `isbn` | — | Busca parcial por ISBN |
| `available` | — | Filtra por `true` ou `false` |

Exemplo: buscar livros cujo título contenha "java", disponíveis, ordenados pelo título:

```bash
curl "http://localhost:8080/api/v1/books?title=java&available=true&page=0&size=5&sortBy=title&direction=asc"
```

A resposta inclui `content`, `page`, `size`, `totalElements`, `totalPages`, `first` e `last`. O tamanho máximo da página é 100; campos de ordenação não permitidos e parâmetros inválidos retornam HTTP 400.

### Exemplo: cadastrar um livro

Requisição:

```http
POST /api/v1/books
Content-Type: application/json
```

Corpo JSON:

```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "available": true
}
```

Exemplo com cURL:

```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "isbn": "9780132350884",
    "available": true
  }'
```

### Exemplo: listar livros

```bash
curl http://localhost:8080/api/v1/books
```

### Exemplo de resposta

```json
{
  "id": 1,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "available": true,
  "createdAt": "2026-12-04T12:00:00Z"
}
```

O valor de `createdAt` é gerado automaticamente; o horário acima é apenas ilustrativo.

## Tratamento de erros

| Status HTTP | Situação |
|---|---|
| 400 Bad Request | Dados de entrada inválidos |
| 404 Not Found | Livro não encontrado |
| 409 Conflict | ISBN já cadastrado |

## Testes

Execute a suíte de testes com:

```bash
mvn clean verify
```

Os testes utilizam H2 em memória, evitando a necessidade de um PostgreSQL separado para essa etapa. A suíte cobre o CRUD, validações, erros padronizados, conflitos de integridade do banco, paginação, filtros combinados, ordenação e parâmetros inválidos. No ambiente principal, o Flyway executa migrations versionadas em `src/main/resources/db/migration`; o Hibernate usa `ddl-auto: validate` para conferir o esquema sem alterá-lo automaticamente.

O workflow do GitHub Actions executa a verificação automaticamente. Consulte a aba [Actions](https://github.com/faelsilvam/portfolio-java-api/actions) para acompanhar os resultados.

## Próximas melhorias

- Autenticação e autorização com Spring Security.
- Observabilidade com logs estruturados e métricas.

## Sobre

Projeto de portfólio desenvolvido para praticar conceitos de desenvolvimento backend com Java, Spring Boot, APIs REST, persistência relacional, documentação e testes automatizados.

**Autor:** [Rafael Silva](https://github.com/faelsilvam)

---

Este projeto tem finalidade educacional e de portfólio. Não foi projetado para uso em produção com dados sensíveis.
