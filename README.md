# Portfolio Java API

API REST desenvolvida com Java e Spring Boot para gerenciamento de livros, com foco em boas práticas de desenvolvimento backend.

## Tecnologias

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Bean Validation
- OpenAPI / Swagger
- JUnit 5
- H2 para testes
- Docker e Docker Compose

## Funcionalidades previstas

- Cadastro, consulta, atualização e exclusão de livros
- Validação dos dados recebidos
- Tratamento de recursos não encontrados
- Prevenção de ISBN duplicado
- Documentação dos endpoints
- Testes automatizados

## Endpoints

Base: `/api/v1/books`

| Método | Endpoint | Objetivo |
|---|---|---|
| GET | `/api/v1/books` | Listar livros |
| GET | `/api/v1/books/{id}` | Consultar livro |
| POST | `/api/v1/books` | Cadastrar livro |
| PUT | `/api/v1/books/{id}` | Atualizar livro |
| DELETE | `/api/v1/books/{id}` | Excluir livro |

## Como executar

Consulte as instruções de configuração e execução nos arquivos do projeto. A aplicação utiliza PostgreSQL; o ambiente de desenvolvimento pode ser iniciado com Docker Compose.

> Projeto de portfólio em desenvolvimento. A execução e os testes devem ser verificados localmente antes de considerar a API pronta para uso.
