# Specs — Spec-Driven Development

Cada HU do MVP tem uma pasta com `spec.md`. A spec é o contrato da HU.

## Como usar

1. Ler `constitution.md`.
2. Abrir a spec da HU.
3. Implementar só o que a spec descreve.
4. Validar pelos cenários de aceite.
5. Só então marcar a HU como pronta.

## Índice das HUs

| HU | Spec | Nome |
|---|---|---|
| HU-01 | [hu-01-preco-sem-login](hu-01-preco-sem-login/spec.md) | Ver preço sem login |
| HU-02 | [hu-02-filtrar-e-buscar](hu-02-filtrar-e-buscar/spec.md) | Filtrar e buscar |
| HU-03 | [hu-03-peca-e-grade](hu-03-peca-e-grade/spec.md) | Ver a peça e a grade |
| HU-04 | [hu-04-cadastro-imediato](hu-04-cadastro-imediato/spec.md) | Criar conta e comprar na hora |
| HU-05 | [hu-05-endereco-manaus](hu-05-endereco-manaus/spec.md) | Cadastrar endereço em Manaus |
| HU-06 | [hu-06-sacola](hu-06-sacola/spec.md) | Montar a sacola |
| HU-07 | [hu-07-minimo-500](hu-07-minimo-500/spec.md) | Exigir mínimo de R$ 500 |
| HU-08 | [hu-08-pedido-site](hu-08-pedido-site/spec.md) | Fechar pedido no site |
| HU-09 | [hu-09-pagamento](hu-09-pagamento/spec.md) | Pagar com PIX, cartão ou boleto |
| HU-10 | [hu-10-entrega-manaus](hu-10-entrega-manaus/spec.md) | Entrega em Manaus |
| HU-11 | [hu-11-pedido-whatsapp](hu-11-pedido-whatsapp/spec.md) | Enviar pedido pelo WhatsApp |
| HU-12 | [hu-12-confirmar-whatsapp](hu-12-confirmar-whatsapp/spec.md) | Confirmar pedido do WhatsApp |
| HU-13 | [hu-13-meus-pedidos](hu-13-meus-pedidos/spec.md) | Ver meus pedidos |
| HU-14 | [hu-14-cadastrar-produtos](hu-14-cadastrar-produtos/spec.md) | Cadastrar produtos |
| HU-15 | [hu-15-configurar-regras](hu-15-configurar-regras/spec.md) | Configurar regras do MVP |
| HU-16 | [hu-16-operar-pedidos](hu-16-operar-pedidos/spec.md) | Operar pedidos |
| HU-17 | [hu-17-consultar-clientes](hu-17-consultar-clientes/spec.md) | Consultar clientes |
| HU-18 | [hu-18-como-comprar](hu-18-como-comprar/spec.md) | Explicar as regras |
| HU-19 | [hu-19-botao-whatsapp](hu-19-botao-whatsapp/spec.md) | Chamar no WhatsApp |

## Ordem de implementação

1. HU-01, HU-02, HU-03
2. HU-06, HU-07
3. HU-04
4. HU-05, HU-08, HU-10
5. HU-09
6. HU-11, HU-12, HU-19
7. HU-13
8. HU-14, HU-15, HU-16, HU-17
9. HU-18
