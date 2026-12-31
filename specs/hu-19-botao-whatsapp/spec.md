# HU-19 — Chamar no WhatsApp

## História

Como visitante, quero um botão de WhatsApp visível, para tirar dúvida antes de comprar.

## Atores

- Visitante
- Cliente

## Pré-condições

- Número de WhatsApp configurado.

## Regras

- O botão aparece no catálogo, na peça e na sacola.
- No celular, o WhatsApp abre direto.
- O número vem da configuração da loja.
- Esta HU abre conversa. O pedido montado é da HU-11.

## Fluxo principal

1. A visitante navega no catálogo, na peça ou na sacola.
2. O frontend obtém o número em `GET /api/store/contact`.
3. Ela toca no botão.
4. O WhatsApp abre com mensagem inicial de atendimento.

## Fluxos alternativos

- Número ausente: o botão não aparece.

## Critérios de aceite

```gherkin
Cenário: Botão no catálogo
  Dado um número de WhatsApp configurado
  Quando a visitante abre o catálogo
  Então o botão de WhatsApp está visível

Cenário: Abrir conversa
  Quando a visitante toca no botão
  Então o WhatsApp abre com o número da loja
```

## Contrato da API

`GET /api/store/contact`

```json
{
  "whatsappNumber": "5592999999999"
}
```

## Dados

- `store_settings.whatsapp_number`

## Interface

- Componente: `WhatsAppFabComponent`
- Presente no layout da loja, na peça e na sacola

## Arquitetura

- Caso de uso: `GetStoreContactUseCase`

## Dependências

- HU-15

## Fora desta HU

- Pedido montado no WhatsApp
- Chat interno

## Pronto quando

- O botão está visível no catálogo, na peça e na sacola.
- Os cenários de aceite passam.
