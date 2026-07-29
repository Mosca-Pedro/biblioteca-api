# API Sistema de Biblioteca

API REST para gerenciamento de uma biblioteca: cadastro de livros, usuários e controle de empréstimos/devoluções.

## API em produção

🔗 URL base: `https://biblioteca-api-4xks.onrender.com`
📄 Documentação interativa (Swagger): `https://biblioteca-api-4xks.onrender.com/swagger-ui.html`

**Atenção:** o plano gratuito do Render "dorme" após 15 minutos de inatividade — o primeiro acesso depois disso pode demorar de 30 a 90 segundos.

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


model        → entidades JPA (Livro, Usuario, Emprestimo)
repository   → interfaces de acesso a dados
service      → regras de negócio
controller   → endpoints REST
security     → JWT (geração, validação, filtro)
config       → configuração do Spring Security e do Swagger
dto          → objetos de entrada da API
exception    → tratamento global de erros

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

1. Suba um MySQL local (instalado direto ou via Docker)
2. Crie um banco chamado `biblioteca`
3. Configure as variáveis de ambiente na sua IDE: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` (veja `.env.example`)
4. Rode a classe `BibliotecaApplication`
5. Acesse a documentação interativa em `http://localhost:8080/swagger-ui.html`

## Deploy (gratuito)

- **Banco MySQL**: [Aiven](https://aiven.io) — plano gratuito, sem cartão de crédito, 1GB de armazenamento. Exige conexão SSL (modo `REQUIRED`)
- **API**: [Render](https://render.com) — plano gratuito, usando o `Dockerfile` incluso no projeto. Conecta direto no repositório do GitHub e faz redeploy automático a cada push na branch `main`

Variáveis de ambiente configuradas no painel do Render: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`.

## Bugs encontrados e corrigidos durante os testes

- **Rotas de segurança não pegavam o caminho exato** (`/livros` sem sufixo) — os `requestMatchers` usavam só `/livros/**`, que não cobre o path exato sem barra. Corrigido incluindo `/livros` e `/livros/**` em cada regra.
- **Restrição de método HTTP não funcionava** — os matchers usavam `"POST"`, `"GET"` etc. como texto (`String`), que o Spring Security interpreta como *padrões de URL*, não como filtro de verbo HTTP. Isso fazia a regra de ADMIN ser ignorada para qualquer método. Corrigido usando o tipo `HttpMethod` (`HttpMethod.POST`, `HttpMethod.GET` etc.) do pacote `org.springframework.http`.
- **Swagger não reconhecia autenticação JWT** — faltava um bean `OpenAPI` configurando o esquema de segurança `bearerAuth`. Adicionado em `config/OpenApiConfig.java`, o que fez o botão "Authorize" aparecer na interface.
