# HU-05 — Cadastrar endereço em Manaus

## História

Como cliente, quero informar um endereço em Manaus, para receber a entrega do MVP.

## Atores

- Cliente
- Visitante no checkout, depois do login

## Pré-condições

- HU-04 concluída para persistir endereço na conta.
- O checkout exige endereço.

## Regras

- CEP válido de Manaus está na faixa `69000-000` a `69099-999`.
- Cidade deve ser Manaus e UF deve ser AM.
- CEP fora dessa faixa impede a entrega no site.
- Endereço fora de Manaus orienta contato pelo WhatsApp.
- A mesma regra vale no cadastro de endereço e no checkout.

## Fluxo principal

1. A cliente informa CEP, rua, número, bairro, cidade e UF.
2. O frontend chama `POST /api/shipping/quote` ou envia o endereço no checkout.
3. O backend valida CEP e cidade.
4. Se for Manaus, o endereço é aceito.

## Fluxos alternativos

- CEP de outro município: a API retorna 422 e a tela mostra o WhatsApp.
- CEP incompleto: a API retorna 400.

## Critérios de aceite

```gherkin
Cenário: Endereço de Manaus aceito
  Dado um CEP 69000-000 da cidade Manaus e UF AM
  Quando a cliente informa o endereço
  Então o checkout aceita a entrega

Cenário: Endereço fora de Manaus bloqueado
  Dado um CEP de Parintins
  Quando a cliente tenta seguir no checkout
  Então a entrega é recusada
  E a tela orienta o contato pelo WhatsApp
```

## Contrato da API

`POST /api/shipping/quote`

Autenticação: pública para cotação; o checkout autenticado revalida o mesmo endereço.

```json
{
  "cep": "69000-000",
  "city": "Manaus",
  "state": "AM"
}
```

Resposta 200: endereço elegível.

Resposta 422:

```json
{
  "code": "DELIVERY_ONLY_MANAUS",
  "message": "No MVP a entrega é somente em Manaus."
}
```

## Dados

- `addresses.cep`
- `addresses.city`
- `addresses.state`

## Interface

- Componente: `AddressFormComponent`
- Usado no checkout

## Arquitetura

- Value object: `ManausCep`
- Caso de uso: `ValidateManausAddressUseCase`

## Dependências

- HU-10 para calcular frete depois da validação
- HU-19 para o atalho de WhatsApp

## Fora desta HU

- Entrega no interior
- Retirada

## Pronto quando

- Só endereço de Manaus avança no checkout.
- Os cenários de aceite passam.
