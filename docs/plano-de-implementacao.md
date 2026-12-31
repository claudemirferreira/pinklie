# Plano de implementação — Pinklie Atacado

Site de venda de roupas no atacado para Manaus. Este plano descreve como cada HU do MVP será implementada.

O desenvolvimento segue SDD — Spec-Driven Development. A constituição e as specs estão em `specs/`. Nenhuma HU entra em código sem a spec correspondente. A spec define o comportamento; este plano define a implementação.

## 1. Regras fechadas

- Preço de atacado visível sem login.
- Cadastro com CPF ou CNPJ.
- Compra liberada na hora, sem aprovação da equipe.
- Pedido mínimo de R$ 500 em produtos, sem frete.
- Pedido fecha no site ou no WhatsApp.
- Entrega do MVP somente em Manaus.
- Pagamento: PIX, cartão e boleto.

## 2. Stack

| Camada | Escolha | Motivo |
|---|---|---|
| Frontend | Angular 22 | Loja e painel em SPA, com rotas e guards |
| Backend | Spring Boot 4.2 + Java 25 | API REST, segurança e transações |
| Arquitetura | Clean Architecture | Domínio isolado de Angular, JPA e gateway |
| Banco | PostgreSQL | Pedido, estoque e pagamento com integridade |
| Migração | Flyway | Schema versionado; Hibernate só valida |
| Auth | Spring Security + JWT | Login da cliente e da equipe |
| Pagamento | Mercado Pago | PIX, cartão e boleto no mesmo gateway |
| Imagens | Upload no backend, pasta `uploads/` | Catálogo próprio no MVP |
| WhatsApp | Link `wa.me` com mensagem pronta | Fecha o pedido no canal que a cliente já usa |

Build:

- Backend: Maven, Java 25
- Frontend: Angular CLI
- Banco local: PostgreSQL

Dependências principais do backend:

- `spring-boot-starter-web`
- `spring-boot-starter-security`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `spring-boot-starter-flyway`
- `flyway-database-postgresql`
- `postgresql`

Configuração obrigatória:

- `spring.jpa.hibernate.ddl-auto=validate`
- `spring.jpa.open-in-view=false`
- `spring.flyway.enabled=true`
- `spring.flyway.locations=classpath:db/migration`

Variáveis de ambiente:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `MERCADO_PAGO_ACCESS_TOKEN`
- `MERCADO_PAGO_WEBHOOK_SECRET`
- `WHATSAPP_NUMBER`
- `APP_CORS_ORIGIN`

## 3. Arquitetura

O repositório fica em dois projetos:

```
pinklie/
  backend/     Spring Boot
  frontend/    Angular
  docs/
```

Fluxo:

```
Angular (loja e admin)
        |
     REST / JWT
        |
Spring Boot
  api  →  application  →  domain
                 ↑
          infrastructure
                 |
     PostgreSQL + Flyway
                 |
     Mercado Pago
```

### Backend — Clean Architecture

```
backend/src/main/java/br/com/pinklie/
  domain/
    model/          entidades e value objects
    repository/     portas de persistência
    service/        regras de domínio
  application/
    usecase/        casos de uso de cada HU
    dto/            entrada e saída dos casos de uso
  infrastructure/
    persistence/    entidades JPA, adapters, repositórios
    payment/        Mercado Pago
    security/       JWT, filtros, hash de senha
    storage/        upload de imagem
  api/
    controller/     endpoints REST
    request/        payloads HTTP
    response/       respostas HTTP
```

Regras da arquitetura:

- `domain` não depende de Spring, JPA, Angular ou Mercado Pago.
- `application` orquestra casos de uso e chama portas do domínio.
- `infrastructure` implementa as portas.
- `api` só traduz HTTP para caso de uso.
- Controller não acessa repositório JPA.

### Frontend — Angular

```
frontend/src/app/
  core/             auth, interceptors, guards, api
  shared/           componentes comuns
  loja/             catálogo, peça, sacola, checkout, conta
  admin/            produtos, pedidos, clientes, configurações
```

- Loja e admin são áreas lazy-loaded.
- `AuthGuard` protege checkout, conta e admin.
- `AdminGuard` protege `/admin`.
- Catálogo, peça, sacola e cadastro ficam públicos.

## 4. Modelo de dados

O schema nasce só por Flyway, em `backend/src/main/resources/db/migration`.

Tabelas:

- `users`: nome, e-mail, senha, WhatsApp, documento, tipo `CPF` ou `CNPJ`, role `CUSTOMER` ou `ADMIN`
- `addresses`: usuário, CEP, rua, número, bairro, cidade, UF
- `categories`: nome, slug, ativa
- `products`: nome, slug, código, descrição, preço de atacado, categoria, ativo
- `product_images`: produto, url, ordem
- `product_variants`: produto, cor, tamanho, estoque, SKU
- `carts` / `cart_items`: usuário ou token anônimo, variante, quantidade
- `orders`: número, usuário, canal `SITE` ou `WHATSAPP`, status, subtotal, frete, total, endereço snapshot
- `order_items`: pedido, variante, quantidade, preço unitário
- `payments`: pedido, método `PIX` | `CARD` | `BOLETO`, status, id externo, payload
- `store_settings`: mínimo em centavos (padrão `50000`), frete Manaus, prazo, flags de PIX/cartão/boleto, WhatsApp

Migrações iniciais:

- `V1__create_users_and_addresses.sql`
- `V2__create_catalog.sql`
- `V3__create_cart.sql`
- `V4__create_orders_and_payments.sql`
- `V5__create_store_settings.sql`
- `V6__seed_admin_and_settings.sql`

Status do pedido:

`AWAITING_PAYMENT` → `PAID` → `SEPARATING` → `OUT_FOR_DELIVERY` → `DELIVERED`

Cancelamento: `CANCELLED`. Pedido de WhatsApp começa em `WHATSAPP_PENDING` até a equipe confirmar.

## 5. Ordem de implementação

1. Base Angular, Spring Boot, PostgreSQL, Flyway e CORS
2. Catálogo público (HU-01, HU-02, HU-03)
3. Sacola e mínimo (HU-06, HU-07)
4. Cadastro e login (HU-04)
5. Checkout, endereço e frete de Manaus (HU-05, HU-08, HU-10)
6. Pagamentos (HU-09)
7. WhatsApp (HU-11, HU-12, HU-19)
8. Conta e pedidos da cliente (HU-13)
9. Painel (HU-14, HU-15, HU-16, HU-17)
10. Página de regras (HU-18)

## 6. Implementação por HU

### HU-01 — Ver preço sem login

**Backend**

- Caso de uso `ListActiveProductsUseCase`.
- `GET /api/catalog/products` é público.
- Retorna preço de atacado e flag de disponibilidade.
- Produto inativo não entra na lista.

**Frontend**

- Rotas `/` e `/catalogo`.
- `ProductCardComponent` mostra o preço sem exigir login.

**Pronto quando**

- Visitante anônimo vê o preço de atacado no card e na peça.

### HU-02 — Filtrar e buscar

**Backend**

- `GET /api/catalog/products` aceita `q`, `categoria`, `tamanho`, `cor`, `precoMin`, `precoMax`.
- Busca por nome, código e slug.
- Tamanho e cor consideram variante com estoque maior que zero.

**Frontend**

- `CatalogFiltersComponent` grava os filtros na URL.
- A listagem recarrega a cada mudança.

**Pronto quando**

- Busca e filtros funcionam juntos no celular e no computador.

### HU-03 — Ver a peça e a grade

**Backend**

- `GET /api/catalog/products/{slug}` devolve fotos, preço e variantes.
- Variante sem estoque vem marcada como indisponível.

**Frontend**

- Rota `/produto/:slug`.
- `VariantPickerComponent` permite quantidade por cor e tamanho.
- Item esgotado fica bloqueado.

**Pronto quando**

- Dá para escolher cor, tamanho e quantidade respeitando o estoque.

### HU-04 — Criar conta e comprar na hora

**Backend**

- `POST /api/auth/register` e `POST /api/auth/login`.
- Valida CPF e CNPJ no domínio.
- Senha com BCrypt.
- Role `CUSTOMER` e status ativo na hora.
- JWT devolvido no cadastro e no login.

**Frontend**

- Rotas `/cadastro` e `/entrar`.
- Token salvo e enviado no interceptor.
- Depois do cadastro, a cliente segue para sacola ou checkout.

**Pronto quando**

- Conta nova com CPF ou CNPJ consegue comprar no mesmo fluxo.

### HU-05 — Cadastrar endereço em Manaus

**Backend**

- Value object `ManausCep` aceita faixa `69000-000` a `69099-999` e UF AM.
- `POST /api/shipping/quote` e o checkout usam a mesma regra.
- CEP fora de Manaus retorna erro de entrega.

**Frontend**

- `AddressFormComponent` no checkout.
- Fora de Manaus, a tela bloqueia a entrega e mostra o WhatsApp.

**Pronto quando**

- Só endereço de Manaus avança no checkout.

### HU-06 — Montar a sacola

**Backend**

- Sacola anônima usa header `X-Cart-Token`.
- No login, `MergeCartUseCase` une a sacola anônima com a da usuária.
- `GET/POST/PATCH/DELETE /api/cart` revalidam estoque.

**Frontend**

- Rota `/sacola`.
- Altera quantidade, remove item e atualiza o total.

**Pronto quando**

- A sacola soma itens, persiste e respeita estoque.

### HU-07 — Exigir mínimo de R$ 500

**Backend**

- `store_settings.min_order_cents` inicia em `50000`.
- `MinOrderPolicy` soma só produtos.
- Sacola, checkout e WhatsApp chamam a mesma política.
- Frete não entra no cálculo.

**Frontend**

- `MinOrderBannerComponent` mostra quanto falta para R$ 500.
- Botões de fechar pedido ficam bloqueados abaixo do mínimo.

**Pronto quando**

- Pedido abaixo de R$ 500 não fecha no site nem no WhatsApp.

### HU-08 — Fechar pedido no site

**Backend**

- `POST /api/checkout` exige JWT.
- `PlaceOrderUseCase` revalida sacola, mínimo, estoque e endereço de Manaus.
- Cria pedido e itens em transação.
- Baixa estoque na criação.
- Limpa a sacola e devolve o número do pedido.

**Frontend**

- Rota `/checkout` protegida por `AuthGuard`.
- Sucesso leva para `/pedido/:numero/pagamento`.

**Pronto quando**

- Pedido válido gera número e segue para pagamento.

### HU-09 — Pagar com PIX, cartão ou boleto

**Backend**

- Porta `PaymentGateway` implementada pelo Mercado Pago.
- `POST /api/payments` cria PIX, cartão ou boleto.
- PIX devolve QR Code e copia-e-cola.
- Cartão usa token do gateway; dado sensível não é gravado.
- Boleto devolve linha digitável e vencimento.
- `POST /api/webhooks/mercadopago` atualiza pagamento e pedido.
- Pagamento aprovado muda o pedido para `PAID`.
- Job cancela pedido vencido e devolve estoque.

**Frontend**

- Rota `/pedido/:numero/pagamento`.
- Mostra PIX, formulário de cartão ou boleto, conforme a escolha.

**Pronto quando**

- Os três meios geram cobrança e o webhook confirma o pagamento.

### HU-10 — Entrega em Manaus

**Backend**

- `QuoteManausShippingUseCase` lê frete e prazo de `store_settings`.
- Pedido grava snapshot do endereço e do frete.

**Frontend**

- Checkout mostra valor e prazo antes de confirmar.
- Não há opção de interior no MVP.

**Pronto quando**

- Checkout só conclui com frete de Manaus calculado.

### HU-11 — Enviar pedido pelo WhatsApp

**Backend**

- `POST /api/orders/whatsapp` exige mínimo de R$ 500.
- Cria pedido `WHATSAPP` com status `WHATSAPP_PENDING`.
- Reserva estoque.
- Devolve número do pedido e texto da mensagem.

**Frontend**

- Botão na sacola chama a API e abre `https://wa.me/<numero>?text=<mensagem>`.
- A mensagem leva itens, grade, total, endereço e nome.

**Pronto quando**

- A mensagem chega pronta e o pedido aparece no painel.

### HU-12 — Confirmar pedido do WhatsApp

**Backend**

- `GET /api/admin/orders/{id}` e `POST /api/admin/orders/{id}/confirm`.
- A equipe ajusta item, frete e pagamento.
- Confirmar muda para `AWAITING_PAYMENT` ou `PAID`.
- Cancelar devolve estoque.

**Frontend**

- Tela `/admin/pedidos/:id` para conferência.

**Pronto quando**

- Pedido do WhatsApp entra no mesmo fluxo de separação e entrega.

### HU-13 — Ver meus pedidos

**Backend**

- `GET /api/account/orders` e `GET /api/account/orders/{numero}` exigem JWT da dona do pedido.

**Frontend**

- Rotas `/conta/pedidos` e `/conta/pedidos/:numero`.
- Mostram status, pagamento, itens e endereço.

**Pronto quando**

- A cliente acompanha pedido do site e do WhatsApp na mesma conta.

### HU-14 — Cadastrar produtos

**Backend**

- Endpoints `/api/admin/products` com role `ADMIN`.
- Salva produto, imagens, preço e variantes.
- Produto inativo sai do catálogo público.

**Frontend**

- Rotas `/admin/produtos`, `/admin/produtos/novo` e `/admin/produtos/:id`.

**Pronto quando**

- A equipe publica uma peça com grade e o preço aparece na loja.

### HU-15 — Configurar regras do MVP

**Backend**

- `GET/PUT /api/admin/settings`.
- Edita mínimo, frete de Manaus, prazo, WhatsApp e flags de pagamento.
- Casos de uso leem a configuração no banco.

**Frontend**

- Rota `/admin/configuracoes`.

**Pronto quando**

- Alterar o mínimo ou o frete vale para o próximo pedido.

### HU-16 — Operar pedidos

**Backend**

- `GET /api/admin/orders` filtra por status, pagamento e canal.
- `PATCH /api/admin/orders/{id}/status` marca separação, saída, entrega ou cancelamento.
- Cancelamento devolve estoque se o pedido ainda não foi entregue.

**Frontend**

- Rota `/admin/pedidos` com fila única de site e WhatsApp.

**Pronto quando**

- A equipe opera os dois canais na mesma fila.

### HU-17 — Consultar clientes

**Backend**

- `GET /api/admin/customers?q=` busca nome, CPF, CNPJ ou WhatsApp.
- `GET /api/admin/customers/{id}` devolve cadastro e histórico.

**Frontend**

- Rotas `/admin/clientes` e `/admin/clientes/:id`.

**Pronto quando**

- A equipe localiza a cliente e vê as compras anteriores.

### HU-18 — Explicar as regras

**Backend**

- `GET /api/store/rules` devolve mínimo, entrega e pagamentos ativos.

**Frontend**

- Rota `/como-comprar`.
- Link no rodapé e no checkout.

**Pronto quando**

- Visitante encontra as regras sem precisar falar com a equipe.

### HU-19 — Chamar no WhatsApp

**Backend**

- `GET /api/store/contact` devolve o número de WhatsApp.

**Frontend**

- `WhatsAppFabComponent` no layout da loja, na peça e na sacola.
- No celular, o link abre o WhatsApp.

**Pronto quando**

- O botão está visível no catálogo, na peça e na sacola.

## 7. Rotas do MVP

**Angular — loja**

- `/` `/catalogo` `/produto/:slug` `/sacola` `/cadastro` `/entrar`
- `/checkout` `/pedido/:numero/pagamento`
- `/conta/pedidos` `/conta/pedidos/:numero`
- `/como-comprar`

**Angular — admin**

- `/admin` `/admin/produtos` `/admin/pedidos` `/admin/clientes` `/admin/configuracoes`

**API pública**

- `GET /api/catalog/products`
- `GET /api/catalog/products/{slug}`
- `POST /api/auth/register`
- `POST /api/auth/login`
- `/api/cart`
- `GET /api/store/rules`
- `GET /api/store/contact`

**API autenticada**

- `POST /api/checkout`
- `POST /api/payments`
- `POST /api/orders/whatsapp`
- `POST /api/shipping/quote`
- `/api/account/orders`

**API admin**

- `/api/admin/products`
- `/api/admin/orders`
- `/api/admin/customers`
- `/api/admin/settings`

**Webhook**

- `POST /api/webhooks/mercadopago`

## 8. Testes mínimos

- Preço aparece sem login.
- CPF e CNPJ válidos criam conta e liberam compra.
- Sacola abaixo de R$ 500 bloqueia site e WhatsApp.
- CEP fora de Manaus bloqueia checkout.
- Pedido com PIX, cartão ou boleto muda de status pelo webhook.
- Pedido expirado devolve estoque.
- Pedido de WhatsApp nasce no painel com a mensagem montada.
- Admin inativa produto e ele some da loja.
- Flyway sobe o schema e o Hibernate valida sem criar tabela.

Testes no backend:

- unidade nos casos de uso e nas políticas de mínimo, CEP e documento
- integração com PostgreSQL e Flyway para checkout e estoque

Testes no frontend:

- catálogo público
- bloqueio do mínimo
- guard de checkout e admin

## 9. Fora do MVP

- Entrega no interior do Amazonas
- Retirada para cliente do interior
- Aviso automático de status
- Cupom
- App
- Marketplace com vários fornecedores
