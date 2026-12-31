# HU-01 — Ver preço sem login

## História

Como visitante, quero ver o preço de atacado de cada peça sem criar conta, para decidir se vale a pena comprar.

## Atores

- Visitante
- Cliente logada
- Equipe, apenas como origem do preço cadastrado

## Pré-condições

- Existe ao menos um produto ativo com preço de atacado.
- O catálogo está publicado.

## Regras

- O preço exibido é o preço de atacado.
- Login não altera o direito de ver o preço.
- Produto inativo não aparece.
- Se todas as variantes tiverem estoque zero, a peça aparece como indisponível e não pode ser comprada.

## Fluxo principal

1. A visitante abre `/` ou `/catalogo`.
2. O frontend chama `GET /api/catalog/products` sem JWT.
3. O backend lista produtos ativos com preço de atacado e disponibilidade.
4. O card mostra nome, foto principal, preço e disponibilidade.
5. A visitante abre a peça e vê o mesmo preço.

## Fluxos alternativos

- Catálogo vazio: a tela informa que não há peças disponíveis.
- Produto sem estoque: o card mostra indisponível e esconde a ação de compra.

## Critérios de aceite

```gherkin
Cenário: Visitante vê preço sem login
  Dado que existe um produto ativo com preço de atacado R$ 39,90
  Quando uma visitante anônima abre o catálogo
  Então o card mostra R$ 39,90
  E nenhuma tela de login é exigida

Cenário: Produto inativo não aparece
  Dado que um produto está inativo
  Quando a visitante abre o catálogo
  Então esse produto não é listado

Cenário: Produto sem estoque fica indisponível
  Dado que todas as variantes de um produto ativo têm estoque zero
  Quando a visitante vê o card
  Então o card mostra indisponível
```

## Contrato da API

`GET /api/catalog/products`

Autenticação: pública.

Resposta 200:

```json
{
  "items": [
    {
      "id": "uuid",
      "slug": "vestido-midi-floral",
      "name": "Vestido midi floral",
      "code": "PK-1001",
      "wholesalePrice": 39.90,
      "imageUrl": "/uploads/pk-1001.jpg",
      "available": true
    }
  ]
}
```

## Dados

- `products.wholesale_price`
- `products.active`
- `product_variants.stock`
- `product_images`

## Interface

- Rotas Angular: `/` e `/catalogo`
- Componente: `ProductCardComponent`
- Preço formatado em real brasileiro

## Arquitetura

- Caso de uso: `ListActiveProductsUseCase`
- Controller: `CatalogController`
- Porta: `ProductRepository`

## Dependências

- HU-14 para existir produto cadastrado

## Fora desta HU

- Filtro e busca
- Grade da peça
- Sacola

## Pronto quando

- Visitante anônima vê o preço de atacado no card e na página da peça.
- Os três cenários de aceite passam.
