# HU-16 — Operar pedidos

## História

Como equipe, quero ver pedidos do site e do WhatsApp na mesma fila, para separar, confirmar pagamento e marcar entrega.

## Atores

- Equipe com role `ADMIN`

## Pré-condições

- Existem pedidos no sistema.
- Admin autenticada.

## Regras

- A fila mostra os dois canais.
- Filtros: status, pagamento e canal.
- Ações: confirmar pagamento manual, marcar separação, saída para entrega, entregue e cancelar.
- Transição inválida é recusada.
- Cancelamento devolve estoque se o pedido ainda não foi entregue.
- Webhook continua sendo a via principal de confirmação automática.
- Pedido entregue não devolve estoque por cancelamento simples.

## Fluxo principal

1. A admin abre `/admin/pedidos`.
2. Filtra a fila.
3. Abre um pedido.
4. Atualiza o status conforme a operação.
5. A cliente vê o novo status em HU-13, se o pedido estiver vinculado à conta.

## Fluxos alternativos

- Confirmação manual de PIX ou boleto quando o webhook atrasar.
- Cancelar pedido pago ainda não entregue: status `CANCELLED` e estoque devolvido.

## Critérios de aceite

```gherkin
Cenário: Fila única
  Dado um pedido SITE e um pedido WHATSAPP
  Quando a admin abre a fila
  Então vê os dois pedidos

Cenário: Marcar entrega
  Dado um pedido OUT_FOR_DELIVERY
  Quando a admin marca entregue
  Então o status fica DELIVERED

Cenário: Cancelar antes da entrega
  Dado um pedido PAID ainda não entregue
  Quando a admin cancela
  Então o estoque é devolvido
```

## Contrato da API

- `GET /api/admin/orders?status=&channel=&payment=`
- `GET /api/admin/orders/{id}`
- `PATCH /api/admin/orders/{id}/status`

```json
{
  "status": "SEPARATING"
}
```

## Dados

- `orders.status`
- `orders.channel`
- `payments.status`
- `product_variants.stock`

## Interface

- Rota: `/admin/pedidos`
- Filtros e ações de status

## Arquitetura

- Casos de uso: `ListAdminOrdersUseCase`, `ChangeOrderStatusUseCase`
- Política: `OrderStatusTransitionPolicy`

## Dependências

- HU-08, HU-09, HU-11, HU-12

## Fora desta HU

- Roteirização de entrega
- Impressão de etiqueta

## Pronto quando

- A equipe opera pedidos do site e do WhatsApp na mesma fila.
- Os cenários de aceite passam.
