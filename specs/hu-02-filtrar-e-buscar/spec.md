# HU-02 — Filtrar e buscar

## História

Como revendedora, quero filtrar por categoria, tamanho, cor e faixa de preço, para montar o mix mais rápido.

## Atores

- Visitante
- Cliente

## Pré-condições

- HU-01 está disponível.
- Existem categorias e variantes cadastradas.

## Regras

- Os filtros funcionam juntos.
- A busca encontra nome, código ou referência.
- Tamanho e cor consideram variante com estoque maior que zero.
- Filtro sem resultado mostra lista vazia, sem erro.
- Os filtros ficam na URL.

## Fluxo principal

1. A revendedora abre `/catalogo`.
2. Informa busca ou escolhe filtros.
3. O frontend chama `GET /api/catalog/products` com query params.
4. A lista é atualizada.
5. A URL guarda o estado dos filtros.

## Fluxos alternativos

- Busca sem resultado: mensagem de nenhum produto encontrado.
- Limpar filtros: volta a lista completa de produtos ativos.

## Critérios de aceite

```gherkin
Cenário: Busca por código
  Dado um produto ativo com código PK-1001
  Quando a revendedora busca PK-1001
  Então o catálogo mostra esse produto

Cenário: Filtros combinados
  Dado produtos ativos de categoria vestido, cor azul e tamanho M
  Quando a revendedora filtra categoria vestido, cor azul e tamanho M
  Então só aparecem peças que atendem aos três filtros e têm estoque

Cenário: Filtro sem resultado
  Quando a revendedora filtra uma combinação inexistente
  Então a tela informa que nenhum produto foi encontrado
```

## Contrato da API

`GET /api/catalog/products?q=&categoria=&tamanho=&cor=&precoMin=&precoMax=`

Autenticação: pública.

| Parâmetro | Tipo | Obrigatório |
|---|---|---|
| q | string | não |
| categoria | slug | não |
| tamanho | string | não |
| cor | string | não |
| precoMin | decimal | não |
| precoMax | decimal | não |

## Dados

- `products.name`, `products.code`, `products.slug`, `products.wholesale_price`
- `categories.slug`
- `product_variants.color`, `product_variants.size`, `product_variants.stock`

## Interface

- Rota: `/catalogo`
- Componente: `CatalogFiltersComponent`
- Campos: busca, categoria, tamanho, cor, preço mínimo, preço máximo

## Arquitetura

- Caso de uso: `SearchCatalogUseCase`
- Query de domínio: `CatalogSearchCriteria`

## Dependências

- HU-01
- HU-14

## Fora desta HU

- Ordenação avançada
- Filtro por tecido

## Pronto quando

- Busca e filtros combinados funcionam no celular e no computador.
- Os cenários de aceite passam.
