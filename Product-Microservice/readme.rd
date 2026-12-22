# VieiraFood

Produto desenvolvido por **Matheus Vieira**. O sistema reúne loja de delivery, painel administrativo e operação interna de restaurante. Usa React, Spring Boot, Java 25, PostgreSQL, Redis e RabbitMQ.

**O sistema registra pedidos e pagamentos informados pela equipe. Não cobra nem processa pagamentos.**

## Iniciar com Docker

Na pasta `Product-Microservice\matheus`, prepare a configuração e inicie os serviços:

```powershell
Copy-Item .env.example .env
# Edite .env: defina uma senha forte para o administrador e para o PostgreSQL.
docker compose up --build -d
docker compose ps
```

Endereços locais:

| Área | Endereço |
|---|---|
| Loja | <http://localhost:8081/> |
| Administração | <http://localhost:8082/gestao.html> |
| Login | <http://localhost:8082/login> |
| Salão e cozinha | <http://localhost:8083/> |
| PostgreSQL | `localhost:5433` |

O administrador informado em `DELIVERY_ADMIN_USERNAME` e `DELIVERY_ADMIN_PASSWORD` é criado apenas se o banco ainda não tiver uma conta. A senha é armazenada como hash BCrypt. Depois do primeiro login, troque essa senha; mudar `.env` não redefine uma conta já existente.

Em banco novo, a configuração de demonstração de `.env.example` usa `admin` / `replace-with-a-long-random-password`. É uma credencial pública para desenvolvimento: substitua-a antes de usar em equipe ou rede compartilhada. Em banco existente, use a senha já salva naquele banco.

## Configuração

Edite `.env` — arquivo ignorado pelo Git — para configurar:

| Variável | Uso |
|---|---|
| `DELIVERY_ADMIN_USERNAME`, `DELIVERY_ADMIN_PASSWORD` | Provisionamento inicial do administrador |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Banco e credenciais PostgreSQL |
| `RABBITMQ_DEFAULT_USER`, `RABBITMQ_DEFAULT_PASS` | Usuário e senha do RabbitMQ |
| `APP_PORT`, `ADMIN_PORT`, `INTERNAL_PORT`, `POSTGRES_PORT` | Portas publicadas no computador |
| `APP_LOG_LEVEL`, `SECURITY_LOG_LEVEL`, `HIBERNATE_SQL_LOG_LEVEL` | Níveis de log |

O volume `delivery-data` preserva o banco. Alterar a senha no `.env` não altera a senha de um PostgreSQL já inicializado; faça a rotação no banco e atualize a configuração. Não apague o volume para trocar a senha.

## O que cada área faz

**Loja:** cardápio por categoria, carrinho, pedidos de delivery/retirada e consulta de status.

**Administração:** pedidos, produtos, categorias, fotos, mesas, meios de pagamento para registro, usuários/permissões, senha administrativa e personalização da loja. Em **Personalizar loja**, altere nome, logo, slogan e textos. A identidade inicial é **VieiraFood**. A logo aceita JPEG/PNG de até 5 MB. **O rodapé, com autoria de Matheus Vieira e VieiraFood, não pode ser editado.**

**Salão e cozinha:** a equipe abre comandas somente para mesas cadastradas pelo administrador, agrupa os produtos por categoria, envia pedidos para a cozinha, atualiza o preparo, imprime comandas e registra o meio informado ao fechar. A seleção de pagamento é apenas para controle; nenhuma transação financeira acontece aqui.

Pedidos novos e mudanças de status são distribuídos pelo RabbitMQ e enviados às telas autenticadas em tempo real. Redis mantém o cache do cardápio; alterações administrativas invalidam esse cache.

## Usuários e permissões

O administrador principal gerencia contas da equipe e concede permissões individualmente. As permissões são verificadas pelo servidor:

| Permissão | Acesso |
|---|---|
| `SALAO_VISUALIZAR` | Consultar mesas e comandas |
| `COMANDA_ABRIR` | Abrir comandas em mesas cadastradas |
| `PEDIDO_ENVIAR_COZINHA` | Escolher produtos e enviar pedidos |
| `COMANDA_FECHAR` | Consultar pagamentos registrados e fechar comandas |
| `COZINHA_VISUALIZAR` | Consultar a fila da cozinha |
| `COZINHA_ATUALIZAR` | Avançar o preparo dos pedidos |

As senhas de administrador e equipe são guardadas como hashes BCrypt. O ícone de olho no formulário mostra somente a nova senha enquanto é digitada; senhas já armazenadas não podem ser recuperadas.

## Rotas principais

### Loja — porta 8081

- `GET /` — loja React.
- `GET /api/menu` — cardápio público.
- `GET /api/site-profile` — nome, logo e textos públicos.
- `POST /api/orders` — criar pedido.
- `GET /api/orders/{id}/status` — acompanhar pedido.
- `GET /media/{arquivo}` — buscar imagem.

### Administração — porta 8082

- `GET /login`, `GET /gestao.html` — login e painel React.
- `GET /api/admin/orders`; `PATCH /api/admin/orders/{id}/status` — pedidos.
- `GET/POST /api/admin/products`; `PUT/DELETE /api/admin/products/{id}` — produtos.
- `GET/POST /api/admin/categories`; `PUT/DELETE /api/admin/categories/{id}` — categorias.
- `GET/POST /api/admin/tables`; `PUT /api/admin/tables/{id}` — mesas.
- `GET/POST /api/admin/payment-methods`; `PUT/DELETE /api/admin/payment-methods/{id}` — meios registrados.
- `GET/PUT /api/admin/site-profile` — consultar e salvar identidade da loja.
- `GET /api/admin/users`; `POST /api/admin/users`; `PUT /api/admin/users/{id}` — equipe e permissões.
- `GET /api/admin/account`; `PUT /api/admin/account/password` — conta e senha.
- `GET /api/admin/events` — eventos SSE autenticados.

O endpoint de identidade aceita `PUT` multipart com parte `perfil` JSON, `logo` opcional e `removerLogo=true` para retirar a logo atual.

### Operação interna — porta 8083

- `GET /operacao.html` — painel React do salão e cozinha.
- `GET /api/internal/tables` — mesas ativas; esta área não cadastra mesas.
- `GET/POST /api/internal/commands` — listar e abrir comandas.
- `POST /api/internal/commands/{id}/orders` — enviar pedido à cozinha.
- `GET /api/internal/kitchen/orders`; `PATCH /api/internal/kitchen/orders/{id}/status` — fila e preparo.
- `GET /api/internal/payment-methods` — meios ativos para registro.
- `POST /api/internal/commands/{id}/close` — registrar fechamento, sem processar o pagamento.
- `GET /api/internal/events` — eventos SSE autenticados.
- `GET /api/internal/account`; `PUT /api/internal/account/password` — conta e senha da equipe.

## Segurança e logs

Administração e operação usam login por sessão, CSRF, autorização por permissões e limitação temporária após falhas repetidas. As senhas são BCrypt; as sessões têm cookie `HttpOnly` e `SameSite=Lax`. Portas separadas ajudam a isolar as áreas, mas não substituem autenticação, HTTPS ou firewall. Por padrão, as portas publicadas ficam vinculadas a `127.0.0.1`; não exponha diretamente o Compose à internet.

Logs não são exibidos na aplicação: consulte-os pelo Docker, que deve ficar acessível apenas a operadores confiáveis:

```powershell
docker compose logs --tail=200 admin
docker compose logs --since=30m -f storefront admin internal
docker compose logs admin | Select-String "ERROR|WARN|request:"
```

Cada requisição registra horário, nível, serviço, método, caminho, status, duração e `X-Request-Id`. Corpos, cookies e senhas não são gravados pelo filtro de requisições. O Docker mantém até três arquivos de 10 MB por container. Ajuste os níveis no `.env` e recrie os serviços para aplicar (`docker compose up -d`).

## Desenvolvimento

Para compilar a interface React:

```powershell
cd frontend
npm ci
npm run build
```

Para executar sem Docker, use Java 25, Maven, PostgreSQL e Redis. Gere os arquivos React e inicie a aplicação em três processos com os perfis `storefront`, `admin` e `internal`.
