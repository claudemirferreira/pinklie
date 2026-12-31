# Constituição — Pinklie Atacado

Este documento é a fonte da verdade do produto. Spec, plano e código seguem estas regras.

## Produto

Pinklie é um site de venda de roupas no atacado. O público do MVP compra para revenda e recebe em Manaus.

## Regras de negócio

1. O preço de atacado é público. Login não é necessário para ver preço.
2. O cadastro aceita CPF ou CNPJ.
3. A conta libera a compra na hora. Não há aprovação da equipe.
4. O pedido mínimo é R$ 500,00 em produtos. Frete não entra no mínimo.
5. O pedido pode fechar no site ou no WhatsApp.
6. A entrega do MVP é somente em Manaus.
7. O pagamento do MVP é PIX, cartão e boleto.
8. Estoque é controlado por variante: cor + tamanho.
9. Pedido do site baixa estoque na criação. Pedido do WhatsApp reserva estoque até confirmação ou cancelamento.
10. Pedido não pago no prazo é cancelado e devolve estoque.

## Stack obrigatória

- Frontend: Angular 22
- Backend: Spring Boot 4.2 + Java 25
- Arquitetura: Clean Architecture
- Banco: PostgreSQL
- Migração: Flyway
- Auth: Spring Security + JWT
- Pagamento: Mercado Pago

## Clean Architecture

- `domain` não depende de Spring, JPA, Angular ou Mercado Pago.
- `application` contém os casos de uso de cada HU.
- `infrastructure` implementa persistência, pagamento, segurança e upload.
- `api` só traduz HTTP para caso de uso.
- Controller não acessa repositório JPA.
- Schema nasce só por Flyway. Hibernate usa `ddl-auto=validate`.

## SDD

1. Nenhuma HU entra em código sem spec aprovada em `specs/`.
2. A spec descreve o comportamento. O plano descreve a implementação.
3. Critério de aceite da spec é o critério de pronto da HU.
4. Mudança de regra atualiza primeiro a constituição e a spec, depois o código.
5. HU fora do MVP não entra nas specs desta pasta.

## Fora do MVP

- Entrega no interior do Amazonas
- Retirada para cliente do interior
- Aviso automático de status
- Cupom
- App
- Marketplace com vários fornecedores
