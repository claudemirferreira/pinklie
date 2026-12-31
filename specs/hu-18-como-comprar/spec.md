# HU-18 — Explicar as regras

## História

Como visitante, quero entender mínimo, cadastro, pagamento e entrega, para comprar sem dúvida.

## Atores

- Visitante
- Cliente

## Pré-condições

- Regras do MVP estão definidas na constituição.
- Configurações vigentes podem ser lidas pela API.

## Regras

A página informa:

- preço de atacado público
- cadastro com CPF ou CNPJ
- compra liberada na hora
- mínimo vigente, padrão R$ 500
- pedido no site ou no WhatsApp
- entrega somente em Manaus
- pagamento com PIX, cartão e boleto, conforme meios ativos

## Fluxo principal

1. A visitante abre `/como-comprar`.
2. O frontend chama `GET /api/store/rules`.
3. A página mostra as regras vigentes.
4. Há link no rodapé e no checkout.

## Fluxos alternativos

- Mínimo alterado no painel: a página mostra o valor novo.

## Critérios de aceite

```gherkin
Cenário: Visitante lê as regras
  Quando a visitante abre /como-comprar
  Então vê mínimo, cadastro, pagamento, entrega em Manaus e WhatsApp

Cenário: Mínimo atualizado
  Dado que a admin alterou o mínimo para R$ 600,00
  Quando a visitante abre /como-comprar
  Então a página mostra R$ 600,00
```

## Contrato da API

`GET /api/store/rules`

Autenticação: pública.

```json
{
  "publicWholesalePrice": true,
  "acceptsCpf": true,
  "acceptsCnpj": true,
  "immediatePurchase": true,
  "minOrder": 500.00,
  "deliveryCity": "Manaus",
  "paymentMethods": ["PIX", "CARD", "BOLETO"],
  "orderChannels": ["SITE", "WHATSAPP"]
}
```

## Dados

- `store_settings`

## Interface

- Rota: `/como-comprar`
- Links no rodapé e no checkout

## Arquitetura

- Caso de uso: `GetStoreRulesUseCase`

## Dependências

- HU-15

## Fora desta HU

- FAQ extenso
- Política jurídica completa

## Pronto quando

- Visitante encontra as regras sem precisar falar com a equipe.
- Os cenários de aceite passam.
