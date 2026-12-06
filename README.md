# Basic Book REST API

API REST para cadastrar, consultar, atualizar e excluir livros. O projeto usa Java 25, Spring Boot 4.2, Spring Data JPA e PostgreSQL.

## Execução local

1. Instale o JDK 25 e inicie o PostgreSQL. Crie o banco `book_rest_api` e execute [scripts/books.sql](scripts/books.sql) nele para criar a tabela e inserir livros de exemplo.
2. Se necessário, ajuste a conexão em [application.yaml](src/main/resources/application.yaml) ou defina `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`.
3. Na raiz do projeto, rode `./mvnw.cmd spring-boot:run` no Windows ou `sh ./mvnw spring-boot:run` no Linux/macOS.

A API fica em `http://localhost:8080/api/books`.

## Endpoints

| Método | Rota | Ação |
| --- | --- | --- |
| `GET` | `/api/books` | Lista os livros |
| `GET` | `/api/books/{id}` | Consulta um livro |
| `POST` | `/api/books` | Cadastra um livro |
| `PUT` | `/api/books/{id}` | Atualiza o título e o autor |
| `DELETE` | `/api/books/{id}` | Exclui um livro |

`POST` e `PUT` exigem `title`, `author` e `yearPublished` no JSON. O `PUT` preserva o ano já cadastrado. Há exemplos em [BookRestAPI.http](BookRestAPI.http).

## Testes

Rode `./mvnw.cmd test` no Windows ou `sh ./mvnw test` no Linux/macOS. Os testes automatizados dispensam uma instância do PostgreSQL.
