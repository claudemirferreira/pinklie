# HU-06 — Montar a sacola

## História

Como revendedora, quero colocar várias peças, cores e tamanhos na sacola, para fechar um pedido só.

## Atores

- Visitante
- Cliente

## Pré-condições

- HU-03 disponível.
- A variante escolhida tem estoque.

## Regras

- A sacola soma quantidade e valor.
- Dá para alterar quantidade ou remover item.
- Sacola anônima persiste por token.
- No login, a sacola anônima é unida à sacola da cliente.
- Toda alteração revalida estoque da variante.
- Quantidade zero remove o item.
- Preço do item é o preço de atacado vigente no momento da consulta.

## Fluxo principal

1. A revendedora adiciona uma variante.
2. O frontend chama `POST /api/cart/items` com `X-Cart-Token` ou JWT.
3. Abre `/sacola`.
4. Altera quantidade ou remove item.
5. Vê subtotal atualizado.

## Fluxos alternativos

- Estoque insuficiente: a API retorna 409 e a sacola mantém a quantidade anterior válida.
- Login com duas sacolas: itens iguais somam quantidade, respeitando estoque.

## Critérios de aceite

```gherkin
Cenário: Adicionar variante
  Dado uma variante com estoque 5
  Quando a revendedora adiciona 2 unidades
  Então a sacola mostra 2 unidades e o subtotal correspondente

Cenário: Persistência anônima
  Dado uma sacola anônima com itens
  Quando a visitante recarrega a página
  Então os itens continuam na sacola

Cenário: União no login
  Dado uma sacola anônima e uma sacola da conta
  Quando a cliente entra
  Então os itens são unidos em uma única sacola
```

## Contrato da API

Header da sacola anônima: `X-Cart-Token`

- `GET /api/cart`
- `POST /api/cart/items`
- `PATCH /api/cart/items/{itemId}`
- `DELETE /api/cart/items/{itemId}`
- `POST /api/cart/merge` após login

`POST /api/cart/items`

```json
{
  "variantId": "uuid",
  "quantity": 2
}
```

## Dados

- `carts`
- `cart_items`
- `product_variants.stock`
- `products.wholesale_price`

## Interface

- Rota: `/sacola`
- Ações: alterar quantidade, remover, ver subtotal

## Arquitetura

- Casos de uso: `AddCartItemUseCase`, `UpdateCartItemUseCase`, `MergeCartUseCase`
- Porta: `CartRepository`

## Dependências

- HU-03
- HU-07 para o aviso de mínimo

## Fora desta HU

- Checkout
- Cupom

## Pronto quando

- A sacola soma itens, persiste e respeita estoque.
- Os cenários de aceite passam.
