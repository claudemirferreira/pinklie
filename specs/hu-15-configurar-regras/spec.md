# HU-15 — Configurar regras do MVP

## História

Como equipe, quero definir mínimo, frete de Manaus e meios de pagamento, para a loja seguir a política do atacado.

## Atores

- Equipe com role `ADMIN`

## Pré-condições

- Existe registro único em `store_settings`.
- Seed inicial: mínimo R$ 500, PIX, cartão e boleto ativos.

## Regras

- O mínimo é editável e vale para novos pedidos.
- Frete e prazo de Manaus são editáveis.
- PIX, cartão e boleto podem ser ligados ou desligados.
- Número de WhatsApp é editável.
- Pedido já criado não muda de mínimo nem de frete.
- Pelo menos um meio de pagamento deve permanecer ativo.

## Fluxo principal

1. A admin abre `/admin/configuracoes`.
2. Altera mínimo, frete, prazo, WhatsApp ou meios de pagamento.
3. Salva.
4. Sacola, checkout e WhatsApp passam a usar a nova regra.

## Fluxos alternativos

- Tentar desligar todos os pagamentos: 422.
- Mínimo menor ou igual a zero: 400.

## Critérios de aceite

```gherkin
Cenário: Alterar mínimo
  Dado o mínimo atual de R$ 500,00
  Quando a admin altera para R$ 600,00
  Então a sacola passa a exigir R$ 600,00 nos novos pedidos

Cenário: Desligar boleto
  Quando a admin desliga boleto
  Então o checkout não oferece boleto
```

## Contrato da API

- `GET /api/admin/settings`
- `PUT /api/admin/settings`

```json
{
  "minOrder": 500.00,
  "manausShipping": 25.00,
  "manausDeadlineDays": 2,
  "whatsappNumber": "5592999999999",
  "pixEnabled": true,
  "cardEnabled": true,
  "boletoEnabled": true
}
```

## Dados

- `store_settings`

## Interface

- Rota: `/admin/configuracoes`

## Arquitetura

- Casos de uso: `GetStoreSettingsUseCase`, `UpdateStoreSettingsUseCase`

## Dependências

- Seed `V6__seed_admin_and_settings.sql`

## Fora desta HU

- Regras de interior
- Cupom

## Pronto quando

- Alterar o mínimo ou o frete vale para o próximo pedido.
- Os cenários de aceite passam.
