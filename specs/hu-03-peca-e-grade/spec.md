# HU-03 — Ver a peça e a grade

## História

Como revendedora, quero ver fotos, grade, tecido e estoque por tamanho, para comprar com segurança.

## Atores

- Visitante
- Cliente

## Pré-condições

- O produto está ativo.
- O produto tem ao menos uma variante.

## Regras

- A página mostra preço de atacado sem login.
- Estoque é por cor e tamanho.
- Variante com estoque zero fica bloqueada.
- A quantidade escolhida não pode ultrapassar o estoque da variante.
- Produto inativo retorna não encontrado.

## Fluxo principal

1. A revendedora abre `/produto/:slug`.
2. O frontend chama `GET /api/catalog/products/{slug}`.
3. A página mostra fotos, nome, código, descrição, preço e grade.
4. Ela escolhe cor, tamanho e quantidade.
5. Adiciona a variante à sacola.

## Fluxos alternativos

- Slug inexistente ou produto inativo: página de produto não encontrado.
- Tentativa de quantidade acima do estoque: a ação é bloqueada e a tela informa o estoque disponível.

## Critérios de aceite

```gherkin
Cenário: Ver grade disponível
  Dado um produto ativo com variante azul M e estoque 8
  Quando a revendedora abre a página da peça
  Então vê a variante azul M disponível
  E pode escolher quantidade até 8

Cenário: Tamanho esgotado bloqueado
  Dado que a variante preta G tem estoque zero
  Quando a revendedora vê a grade
  Então a opção preta G está bloqueada

Cenário: Produto inativo
  Dado um produto inativo
  Quando alguém abre /produto/slug-inativo
  Então a API retorna 404
```

## Contrato da API

`GET /api/catalog/products/{slug}`

Autenticação: pública.

Resposta 200:

```json
{
  "id": "uuid",
  "slug": "vestido-midi-floral",
  "name": "Vestido midi floral",
  "code": "PK-1001",
  "description": "Vestido em viscose",
  "wholesalePrice": 39.90,
  "images": ["/uploads/pk-1001-1.jpg"],
  "variants": [
    {
      "id": "uuid",
      "sku": "PK-1001-AZ-M",
      "color": "Azul",
      "size": "M",
      "stock": 8,
      "available": true
    }
  ]
}
```

Resposta 404: produto inexistente ou inativo.

## Dados

- `products`
- `product_images`
- `product_variants`

## Interface

- Rota: `/produto/:slug`
- Componentes: `ProductGalleryComponent`, `VariantPickerComponent`

## Arquitetura

- Caso de uso: `GetProductDetailUseCase`

## Dependências

- HU-01
- HU-06 para adicionar à sacola
- HU-14

## Fora desta HU

- Avaliação de produto
- Tabela de medidas avançada

## Pronto quando

- A grade respeita estoque por cor e tamanho.
- Os cenários de aceite passam.
