# HU-12 — Confirmar pedido do WhatsApp

## História

Como atendente, quero confirmar estoque, frete e pagamento do pedido que chegou pelo WhatsApp, para não vender peça indisponível.

## Atores

- Equipe com role `ADMIN`
- Cliente, depois da confirmação

## Pré-condições

- HU-11 criou pedido `WHATSAPP_PENDING`.
- A atendente está autenticada como admin.

## Regras

- Só admin acessa a conferência.
- A equipe pode ajustar item, frete e forma de pagamento.
- Confirmar muda o status para `AWAITING_PAYMENT` ou `PAID`, conforme o combinado.
- Se a confirmação exigir pagamento no site, o status fica `AWAITING_PAYMENT`.
- Se o pagamento já foi combinado e confirmado pela equipe, o status fica `PAID`.
- Cancelar devolve o estoque reservado.
- Pedido confirmado segue o fluxo de separação e entrega em Manaus.

## Fluxo principal

1. A atendente abre `/admin/pedidos/:id`.
2. Confere itens, estoque, endereço e total.
3. Ajusta o que foi combinado no WhatsApp.
4. Confirma o pedido.
5. O pedido entra na fila operacional.

## Fluxos alternativos

- Item sem estoque: a equipe remove ou reduz a quantidade antes de confirmar.
- Cliente desiste: a equipe cancela e o estoque volta.
- Usuário sem role admin: 403.

## Critérios de aceite

```gherkin
Cenário: Confirmar pedido WhatsApp
  Dado um pedido WHATSAPP_PENDING
  Quando a admin confirma com pagamento já recebido
  Então o status passa para PAID
  E o pedido segue para separação

Cenário: Cancelar pedido WhatsApp
  Dado um pedido WHATSAPP_PENDING com estoque reservado
  Quando a admin cancela
  Então o status fica CANCELLED
  E o estoque é devolvido
```

## Contrato da API

- `GET /api/admin/orders/{id}`
- `PATCH /api/admin/orders/{id}`
- `POST /api/admin/orders/{id}/confirm`
- `POST /api/admin/orders/{id}/cancel`

Autenticação: JWT `ADMIN`

`POST /api/admin/orders/{id}/confirm`

```json
{
  "paymentAlreadyReceived": true,
  "shipping": 25.00
}
```

## Dados

- `orders`
- `order_items`
- `product_variants.stock`

## Interface

- Rota: `/admin/pedidos/:id`
- Ações: ajustar, confirmar, cancelar

## Arquitetura

- Casos de uso: `ConfirmWhatsAppOrderUseCase`, `CancelOrderUseCase`
- Guard: `AdminGuard`

## Dependências

- HU-11
- HU-16

## Fora desta HU

- Negociação automática de preço

## Pronto quando

- Pedido do WhatsApp entra no mesmo fluxo de separação e entrega.
- Os cenários de aceite passam.
