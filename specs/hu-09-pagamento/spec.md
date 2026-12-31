# HU-09 — Pagar com PIX, cartão ou boleto

## História

Como cliente, quero escolher PIX, cartão ou boleto, para pagar do jeito que for melhor.

## Atores

- Cliente
- Mercado Pago
- Job de expiração

## Pré-condições

- HU-08 criou pedido `AWAITING_PAYMENT`.
- O meio escolhido está ativo em `store_settings`.

## Regras

- Meios do MVP: PIX, cartão e boleto.
- Dado sensível de cartão não é gravado no banco da loja.
- PIX tem prazo de validade.
- Boleto tem vencimento.
- Pagamento aprovado muda o pedido para `PAID`.
- Pedido não pago no prazo vira `CANCELLED` e devolve estoque.
- Webhook é a via principal de confirmação.
- Webhook repetido não duplica baixa nem status.

## Fluxo principal

1. A cliente abre `/pedido/:numero/pagamento`.
2. Escolhe PIX, cartão ou boleto.
3. O frontend chama `POST /api/payments`.
4. PIX mostra QR Code e copia-e-cola.
5. Cartão envia token do gateway.
6. Boleto mostra linha digitável.
7. O Mercado Pago notifica `POST /api/webhooks/mercadopago`.
8. O pedido passa para `PAID`.

## Fluxos alternativos

- Cartão recusado: pedido continua `AWAITING_PAYMENT` e a cliente pode tentar de novo.
- Meio desligado no painel: a API retorna 422.
- PIX ou boleto vencido: job cancela o pedido e devolve estoque.

## Critérios de aceite

```gherkin
Cenário: PIX aprovado
  Dado um pedido aguardando pagamento
  Quando o webhook informa PIX aprovado
  Então o pedido fica PAID

Cenário: Cartão sem gravar dado sensível
  Quando a cliente paga com cartão
  Então o banco da loja não armazena número nem CVV

Cenário: Pedido expirado
  Dado um PIX vencido e não pago
  Quando o prazo acaba
  Então o pedido é cancelado
  E o estoque volta
```

## Contrato da API

`POST /api/payments`

```json
{
  "orderNumber": "PK-2026-0001",
  "method": "PIX"
}
```

`method`: `PIX` | `CARD` | `BOLETO`

Resposta PIX:

```json
{
  "paymentId": "uuid",
  "method": "PIX",
  "status": "PENDING",
  "qrCode": "000201...",
  "qrCodeBase64": "...",
  "expiresAt": "2026-12-31T14:00:00Z"
}
```

`POST /api/webhooks/mercadopago`

- Valida origem
- Idempotente por id externo

## Dados

- `payments.method`
- `payments.status`
- `payments.external_id`
- `payments.payload`
- `orders.status`

## Interface

- Rota: `/pedido/:numero/pagamento`
- Estados: pendente, aprovado, recusado, expirado

## Arquitetura

- Porta: `PaymentGateway`
- Adapter: `MercadoPagoPaymentGateway`
- Casos de uso: `CreatePaymentUseCase`, `HandlePaymentWebhookUseCase`, `ExpireUnpaidOrdersUseCase`

## Dependências

- HU-08
- HU-15 para ligar ou desligar meios

## Fora desta HU

- Split de pagamento
- Carteira interna

## Pronto quando

- Os três meios geram cobrança e o webhook confirma o pagamento.
- Os cenários de aceite passam.
