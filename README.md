# Portfolio Java API

REST API de gerenciamento de livros, desenvolvida como projeto de portfólio para demonstrar fundamentos de backend com Java e Spring Boot.

## Tecnologias
- Java 21
- Spring Boot 3
- Spring Web e Spring Data JPA
- PostgreSQL
- Bean Validation
- OpenAPI / Swagger UI
- JUnit 5, Spring Boot Test e H2
- Docker Compose

## Funcionalidades
- Criar, listar, consultar, atualizar e excluir livros.
- Validação de campos obrigatórios e tamanho máximo.
- Tratamento de ISBN duplicado (HTTP 409).
- Resposta HTTP 404 quando o livro não existe.
- Documentação interativa via Swagger UI.
- Testes de integração do controller com banco H2 em memória.

## Executar localmente

Requisitos: Java 21, Maven e Docker.

1. Suba o PostgreSQL:
   ```bash
   docker compose up -d db
   ```
2. Execute a aplicação:
   ```bash
   mvn spring-boot:run
   ```
3. Acesse:
   - API: http://localhost:8080/api/v1/books
   - Swagger: http://localhost:8080/docs

## Executar testes
```bash
mvn test
```

## Exemplos

Criar livro:
```http
POST /api/v1/books
Content-Type: application/json

{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "available": true
}
```

Rotas:
| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/v1/books` | Lista livros |
| GET | `/api/v1/books/{id}` | Consulta livro |
| POST | `/api/v1/books` | Cadastra livro |
| PUT | `/api/v1/books/{id}` | Atualiza livro |
| DELETE | `/api/v1/books/{id}` | Remove livro |

## Próximas evoluções
- Paginação, filtros e ordenação.
- Flyway para versionamento de migrations.
- Autenticação e autorização com Spring Security.
- Testes de repositório e regras de negócio.
- Pipeline CI com GitHub Actions.

## Nota
Projeto de estudo/portfólio. Não contém autenticação nem deve ser usado com dados sensíveis em produção.
