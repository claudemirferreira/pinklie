# HU-14 — Cadastrar produtos

## História

Como equipe, quero cadastrar peça, fotos, grade, preço e estoque, para o catálogo ficar atualizado.

## Atores

- Equipe com role `ADMIN`

## Pré-condições

- Admin autenticada.
- Existe categoria para associar o produto.

## Regras

- Cada combinação de cor e tamanho tem estoque próprio.
- Preço cadastrado é o preço de atacado.
- Produto inativo some da loja.
- Preço alterado aparece na hora para a visitante.
- SKU da variante é único.
- Slug do produto é único.

## Fluxo principal

1. A admin abre `/admin/produtos/novo`.
2. Informa nome, código, categoria, descrição, preço e fotos.
3. Cadastra variantes com cor, tamanho e estoque.
4. Salva como ativo.
5. A peça aparece no catálogo público com o preço.

## Fluxos alternativos

- Código ou slug duplicado: 409.
- Sem variante: o produto não pode ser publicado.
- Inativar produto: some do catálogo e da busca.

## Critérios de aceite

```gherkin
Cenário: Publicar produto
  Dado uma admin autenticada
  Quando cadastra um produto ativo com variante e preço
  Então a visitante vê a peça e o preço no catálogo

Cenário: Inativar produto
  Dado um produto ativo
  Quando a admin inativa o produto
  Então ele some da loja
```

## Contrato da API

- `GET /api/admin/products`
- `POST /api/admin/products`
- `GET /api/admin/products/{id}`
- `PUT /api/admin/products/{id}`
- `PATCH /api/admin/products/{id}/activation`
- `POST /api/admin/products/{id}/images`

Autenticação: JWT `ADMIN`

## Dados

- `products`
- `product_images`
- `product_variants`
- `categories`

## Interface

- Rotas: `/admin/produtos`, `/admin/produtos/novo`, `/admin/produtos/:id`
- `AdminGuard`

## Arquitetura

- Casos de uso: `CreateProductUseCase`, `UpdateProductUseCase`, `SetProductActivationUseCase`
- Porta: `ImageStorage`

## Dependências

- Base de categorias no seed ou no próprio admin

## Fora desta HU

- Importação em massa
- Integração com ERP

## Pronto quando

- A equipe publica uma peça com grade e o preço aparece na loja.
- Os cenários de aceite passam.
