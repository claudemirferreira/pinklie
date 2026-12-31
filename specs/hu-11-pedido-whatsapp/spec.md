# HU-11 — Enviar pedido pelo WhatsApp

## História

Como cliente, quero mandar a sacola montada no WhatsApp, para fechar com a equipe do jeito que já compro.

## Atores

- Visitante ou cliente
- Equipe, como destinatária da mensagem

## Pré-condições

- HU-06 e HU-07 atendidas.
- Número de WhatsApp configurado.
- Sacola com mínimo de R$ 500.

## Regras

- O botão só funciona com mínimo atingido.
- A API revalida estoque.
- O pedido é gravado com canal `WHATSAPP` e status `WHATSAPP_PENDING`.
- Estoque fica reservado até confirmação ou cancelamento.
- A mensagem leva número do pedido, itens, cores, tamanhos, quantidades, total, endereço quando houver, e nome quando houver.
- Abaixo do mínimo, o envio é recusado.

## Fluxo principal

1. A cliente monta a sacola com pelo menos R$ 500.
2. Aciona enviar pelo WhatsApp.
3. O frontend chama `POST /api/orders/whatsapp`.
4. O backend cria o pedido e devolve a mensagem.
5. O navegador abre `https://wa.me/<numero>?text=<mensagem>`.
6. O pedido aparece no painel.

## Fluxos alternativos

- Mínimo não atingido: 422 e WhatsApp não abre.
- Estoque insuficiente: 409.
- Cliente anônima: o pedido pode nascer sem conta, identificado pelo WhatsApp informado.

## Critérios de aceite

```gherkin
Cenário: Pedido WhatsApp válido
  Dado uma sacola de R$ 500,00
  Quando a cliente envia pelo WhatsApp
  Então um pedido WHATSAPP_PENDING é criado
  E a mensagem contém itens, grade e total
  E o estoque fica reservado

Cenário: Abaixo do mínimo
  Dado uma sacola de R$ 300,00
  Quando tenta enviar pelo WhatsApp
  Então o pedido não é criado
```

## Contrato da API

`POST /api/orders/whatsapp`

```json
{
  "customerName": "Maria Silva",
  "whatsapp": "92999999999",
  "address": {
    "cep": "69000-000",
    "street": "Rua A",
    "number": "10",
    "district": "Centro",
    "city": "Manaus",
    "state": "AM"
  }
}
```

Resposta 201:

```json
{
  "orderNumber": "PK-2026-0002",
  "status": "WHATSAPP_PENDING",
  "whatsappUrl": "https://wa.me/5592...?... "
}
```

## Dados

- `orders.channel = WHATSAPP`
- `orders.status = WHATSAPP_PENDING`
- reserva em `product_variants.stock`

## Interface

- Botão na `/sacola`
- Abertura do WhatsApp no celular e no computador

## Arquitetura

- Caso de uso: `CreateWhatsAppOrderUseCase`
- Serviço: `WhatsAppMessageFormatter`

## Dependências

- HU-06, HU-07, HU-19
- HU-12 para confirmação

## Fora desta HU

- API oficial do WhatsApp
- Chat dentro do site

## Pronto quando

- A mensagem chega pronta e o pedido aparece no painel.
- Os cenários de aceite passam.
