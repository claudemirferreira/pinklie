# HU-10 — Entrega em Manaus

## História

Como cliente, quero ver frete e prazo da entrega em Manaus, para decidir a compra antes de pagar.

## Atores

- Cliente
- Equipe, ao configurar frete e prazo

## Pré-condições

- HU-05 validou endereço de Manaus.
- `store_settings` tem frete e prazo de Manaus.

## Regras

- O MVP oferece entrega somente para endereço em Manaus.
- Frete e prazo aparecem antes da confirmação.
- O pedido grava snapshot do endereço e do frete.
- Não existe opção de interior neste MVP.
- Frete não entra no mínimo de R$ 500.

## Fluxo principal

1. A cliente informa endereço válido de Manaus.
2. O frontend chama `POST /api/shipping/quote`.
3. A tela mostra valor do frete e prazo.
4. O checkout soma frete ao total.
5. O pedido grava o frete cotado.

## Fluxos alternativos

- Endereço fora de Manaus: 422, sem cotação de entrega.
- Frete alterado no painel: nova cotação usa o valor novo; pedido já criado mantém o snapshot.

## Critérios de aceite

```gherkin
Cenário: Cotação em Manaus
  Dado um endereço válido de Manaus
  E frete configurado de R$ 25,00 com prazo de 2 dias
  Quando a cliente cota a entrega
  Então vê R$ 25,00 e o prazo de 2 dias

Cenário: Total do pedido
  Dado subtotal de R$ 500,00 e frete de R$ 25,00
  Quando o pedido é criado
  Então o total é R$ 525,00
  E o mínimo continua calculado só sobre R$ 500,00
```

## Contrato da API

`POST /api/shipping/quote`

Resposta 200:

```json
{
  "eligible": true,
  "city": "Manaus",
  "shipping": 25.00,
  "deadlineDays": 2
}
```

## Dados

- `store_settings.manaus_shipping_cents`
- `store_settings.manaus_deadline_days`
- `orders.shipping_cents`
- snapshot de endereço em `orders`

## Interface

- Componente: `ShippingOptionComponent`
- Exibido no checkout

## Arquitetura

- Caso de uso: `QuoteManausShippingUseCase`

## Dependências

- HU-05
- HU-15

## Fora desta HU

- Frete por bairro
- Transportadora do interior
- Retirada

## Pronto quando

- Checkout só conclui com frete de Manaus calculado.
- Os cenários de aceite passam.
