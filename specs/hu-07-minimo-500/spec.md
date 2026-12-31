# HU-07 — Exigir mínimo de R$ 500

## História

Como atacadista, quero bloquear pedido abaixo de R$ 500, para manter a regra do atacado.

## Atores

- Visitante
- Cliente
- Equipe, ao alterar o mínimo no futuro; o padrão inicial é R$ 500

## Pré-condições

- HU-06 disponível.
- `store_settings.min_order_cents` existe.

## Regras

- O mínimo padrão é R$ 500,00, gravado como `50000` centavos.
- O cálculo usa só o valor dos produtos.
- Frete não entra no mínimo.
- Site e WhatsApp usam a mesma regra.
- Abaixo do mínimo, o pedido não fecha.
- A tela mostra quanto falta para atingir o mínimo.

## Fluxo principal

1. A sacola calcula o subtotal dos produtos.
2. Compara com o mínimo vigente.
3. Se faltar valor, mostra o restante e bloqueia checkout e WhatsApp.
4. Se atingir o mínimo, libera os dois canais.

## Fluxos alternativos

- Mínimo alterado no painel: novos pedidos usam o novo valor.
- Frete alto: não ajuda a atingir o mínimo.

## Critérios de aceite

```gherkin
Cenário: Abaixo do mínimo
  Dado uma sacola com produtos somando R$ 420,00
  Quando a cliente tenta fechar o pedido
  Então o sistema bloqueia o site e o WhatsApp
  E informa que faltam R$ 80,00

Cenário: Mínimo atingido
  Dado uma sacola com produtos somando R$ 500,00
  Quando a cliente segue para o checkout
  Então o pedido pode avançar

Cenário: Frete fora do mínimo
  Dado produtos de R$ 480,00 e frete de R$ 30,00
  Quando o mínimo é validado
  Então o pedido continua abaixo do mínimo
```

## Contrato da API

`GET /api/cart` inclui:

```json
{
  "subtotal": 420.00,
  "minOrder": 500.00,
  "missingToMinOrder": 80.00,
  "minOrderReached": false
}
```

Checkout e WhatsApp retornam 422 se `minOrderReached` for falso.

## Dados

- `store_settings.min_order_cents`
- itens da sacola e preço de atacado

## Interface

- Componente: `MinOrderBannerComponent`
- Botões de checkout e WhatsApp desabilitados abaixo do mínimo

## Arquitetura

- Política de domínio: `MinOrderPolicy`
- Usada por `PlaceOrderUseCase` e `CreateWhatsAppOrderUseCase`

## Dependências

- HU-06
- HU-15 para editar o mínimo

## Fora desta HU

- Mínimo por peça
- Mínimo por categoria

## Pronto quando

- Pedido abaixo de R$ 500 não fecha no site nem no WhatsApp.
- Os cenários de aceite passam.
