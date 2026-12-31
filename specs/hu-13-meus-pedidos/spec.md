# HU-13 — Ver meus pedidos

## História

Como cliente, quero ver status, itens, pagamento e entrega, para saber em que pé está a compra.

## Atores

- Cliente autenticada

## Pré-condições

- HU-04 concluída.
- Existe pedido vinculado à conta, do site ou do WhatsApp.

## Regras

- A cliente só vê os próprios pedidos.
- Pedido de outra conta retorna 404.
- Status visíveis: `WHATSAPP_PENDING`, `AWAITING_PAYMENT`, `PAID`, `SEPARATING`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`.
- O detalhe mostra itens, pagamento, total e endereço de Manaus.

## Fluxo principal

1. A cliente abre `/conta/pedidos`.
2. O frontend chama `GET /api/account/orders`.
3. Ela abre um pedido.
4. Vê status, itens, pagamento e endereço.

## Fluxos alternativos

- Sem pedidos: lista vazia.
- Sem login: redireciona para `/entrar`.
- Pedido de WhatsApp feito sem conta: só aparece se depois for vinculado; no MVP, pedido anônimo de WhatsApp é acompanhado pela equipe.

## Critérios de aceite

```gherkin
Cenário: Listar pedidos da conta
  Dado uma cliente com dois pedidos
  Quando ela abre /conta/pedidos
  Então vê os dois pedidos com status e total

Cenário: Pedido de outra cliente
  Dado um pedido de outra conta
  Quando a cliente tenta abrir esse número
  Então a API retorna 404
```

## Contrato da API

- `GET /api/account/orders`
- `GET /api/account/orders/{orderNumber}`

Autenticação: JWT `CUSTOMER`

## Dados

- `orders`
- `order_items`
- `payments`

## Interface

- Rotas: `/conta/pedidos` e `/conta/pedidos/:numero`
- `AuthGuard`

## Arquitetura

- Casos de uso: `ListMyOrdersUseCase`, `GetMyOrderUseCase`

## Dependências

- HU-04, HU-08, HU-09
- HU-11 quando o pedido WhatsApp estiver vinculado à conta

## Fora desta HU

- Aviso automático de status
- Rastreio de transportadora

## Pronto quando

- A cliente acompanha pedido do site e do WhatsApp vinculado na mesma conta.
- Os cenários de aceite passam.
