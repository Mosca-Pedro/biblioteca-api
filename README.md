# API Sistema de Biblioteca

API REST para gerenciamento de uma biblioteca: cadastro de livros, usuários e controle de empréstimos/devoluções.

## O que o sistema faz

- Cadastra e consulta livros (com controle de exemplares disponíveis)
- Cadastra usuários e autentica via JWT
- Registra empréstimos, validando se há exemplares disponíveis
- Registra devoluções, devolvendo o exemplar ao estoque
- Marca automaticamente empréstimos como atrasados quando o prazo vence
- Rotas administrativas (criar/editar/excluir livros, ver atrasados) exigem papel ADMIN

## Stack

Java 17 · Spring Boot 3 · Spring Data JPA · Spring Security (JWT) · MySQL · Maven

## Estrutura de pacotes

```
model        → entidades JPA (Livro, Usuario, Emprestimo)
repository   → interfaces de acesso a dados
service      → regras de negócio
controller   → endpoints REST
security     → JWT (geração, validação, filtro)
config       → configuração do Spring Security
dto          → objetos de entrada da API
exception    → tratamento global de erros
```

## Regras de negócio principais

- Um empréstimo só é criado se `quantidadeDisponivel > 0` no livro
- Ao emprestar: `quantidadeDisponivel` do livro é decrementada
- Ao devolver: `quantidadeDisponivel` é incrementada e o status muda para DEVOLVIDO
- Prazo padrão de devolução: 14 dias
- Empréstimos ATIVOS com prazo vencido são marcados como ATRASADO automaticamente ao consultar `/emprestimos/atrasados`

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/auth/registrar` | público | Cria usuário (papel LEITOR) e retorna token |
| POST | `/auth/login` | público | Autentica e retorna token |
| GET | `/livros` | público | Lista livros (filtros: `?titulo=` ou `?autor=`) |
| GET | `/livros/{id}` | público | Busca livro por id |
| POST | `/livros` | ADMIN | Cria livro |
| PUT | `/livros/{id}` | ADMIN | Atualiza livro |
| DELETE | `/livros/{id}` | ADMIN | Remove livro |
| POST | `/emprestimos` | autenticado | Cria empréstimo (`livroId`, `usuarioId`) |
| PUT | `/emprestimos/{id}/devolver` | autenticado | Registra devolução |
| GET | `/emprestimos/usuario/{id}` | autenticado | Histórico de empréstimos do usuário |
| GET | `/emprestimos/atrasados` | ADMIN | Lista empréstimos atrasados |

Todas as rotas autenticadas exigem o header `Authorization: Bearer <token>`.

## Como rodar localmente

1. Suba um MySQL local (ou use Docker: `docker run -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=biblioteca -p 3306:3306 mysql:8`)
2. Copie `.env.example` para `.env` e preencha as variáveis
3. Exporte as variáveis no terminal (ou configure na sua IDE) e rode:
   ```
   mvn spring-boot:run
   ```
4. Acesse a documentação interativa em `http://localhost:8080/swagger-ui.html`

## Deploy (gratuito)

- **Banco MySQL**: Clever Cloud (plano DEV gratuito)
- **API**: Render, usando o `Dockerfile` incluso no projeto — conecte o repositório do GitHub e configure as variáveis de ambiente (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`) no painel do Render

O plano gratuito do Render "dorme" após 15 minutos sem uso — o primeiro acesso depois disso pode levar de 30 a 90 segundos.
