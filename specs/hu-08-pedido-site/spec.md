# HU-08 — Fechar pedido no site

## História

Como cliente logada, quero finalizar a compra no site, para pagar e acompanhar o pedido.

## Atores

- Cliente
- Sistema de estoque

## Pré-condições

- HU-04, HU-05, HU-06, HU-07 e HU-10 atendidas.
- Cliente autenticada.
- Sacola com mínimo atingido.
- Endereço de Manaus válido.

## Regras

- Checkout exige JWT.
- O servidor revalida sacola, mínimo, estoque e endereço.
- Pedido e itens nascem na mesma transação.
- Estoque baixa na criação do pedido do site.
- A sacola é limpa depois do pedido criado.
- O pedido recebe número único.
- Status inicial: `AWAITING_PAYMENT`.
- Canal: `SITE`.

## Fluxo principal

1. A cliente abre `/checkout`.
2. Confirma endereço, frete e segue.
3. O frontend chama `POST /api/checkout`.
4. O backend cria o pedido e baixa estoque.
5. A cliente é enviada para `/pedido/:numero/pagamento`.

## Fluxos alternativos

- Sem login: redireciona para `/entrar`.
- Estoque mudou: 409 e a sacola é atualizada.
- Mínimo não atingido: 422.
- Endereço fora de Manaus: 422.

## Critérios de aceite

```gherkin
Cenário: Pedido válido
  Dado uma cliente logada com sacola de R$ 500,00 e endereço em Manaus
  Quando ela confirma o checkout
  Então o pedido é criado com status AWAITING_PAYMENT
  E o estoque das variantes é baixado
  E a sacola fica vazia

Cenário: Checkout sem login
  Dado uma visitante anônima
  Quando tenta abrir /checkout
  Então é enviada para o login
```

## Contrato da API

`POST /api/checkout`

Autenticação: JWT `CUSTOMER`

```json
{
  "addressId": "uuid"
}
```

Resposta 201:

```json
{
  "orderNumber": "PK-2026-0001",
  "status": "AWAITING_PAYMENT",
  "subtotal": 500.00,
  "shipping": 25.00,
  "total": 525.00
}
```

## Dados

- `orders`
- `order_items`
- `product_variants.stock`
- snapshot de endereço em `orders`

## Interface

- Rota: `/checkout` com `AuthGuard`
- Destino: `/pedido/:numero/pagamento`

## Arquitetura

- Caso de uso: `PlaceOrderUseCase`
- Transação no adapter de persistência

## Dependências

- HU-04, HU-05, HU-06, HU-07, HU-10
- HU-09 para pagar

## Fora desta HU

- Pagamento em si
- Pedido por WhatsApp

## Pronto quando

- Pedido válido gera número e segue para pagamento.
- Os cenários de aceite passam.
