# HU-17 — Consultar clientes

## História

Como equipe, quero ver cadastro, cidade e histórico de compra, para atender melhor a revendedora.

## Atores

- Equipe com role `ADMIN`

## Pré-condições

- Existem clientes cadastradas.
- Admin autenticada.

## Regras

- A busca encontra nome, CPF, CNPJ ou WhatsApp.
- O detalhe mostra dados cadastrais, endereços e pedidos anteriores.
- Cliente inexiste: 404.
- Usuário sem role admin: 403.

## Fluxo principal

1. A admin abre `/admin/clientes`.
2. Busca por nome, documento ou WhatsApp.
3. Abre a cliente.
4. Vê cadastro e histórico de pedidos.

## Fluxos alternativos

- Busca sem resultado: lista vazia.
- Cliente sem pedido: detalhe mostra histórico vazio.

## Critérios de aceite

```gherkin
Cenário: Buscar por CPF
  Dado uma cliente com CPF cadastrado
  Quando a admin busca esse CPF
  Então a cliente aparece no resultado

Cenário: Ver histórico
  Dado uma cliente com pedidos
  Quando a admin abre o detalhe
  Então vê os pedidos anteriores
```

## Contrato da API

- `GET /api/admin/customers?q=`
- `GET /api/admin/customers/{id}`

Autenticação: JWT `ADMIN`

## Dados

- `users`
- `addresses`
- `orders`

## Interface

- Rotas: `/admin/clientes` e `/admin/clientes/:id`

## Arquitetura

- Casos de uso: `SearchCustomersUseCase`, `GetCustomerDetailUseCase`

## Dependências

- HU-04
- HU-13 / HU-16 para histórico

## Fora desta HU

- Edição cadastral pela equipe
- Bloqueio de cliente

## Pronto quando

- A equipe localiza a cliente e vê as compras anteriores.
- Os cenários de aceite passam.
