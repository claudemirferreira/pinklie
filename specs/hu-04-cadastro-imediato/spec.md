# HU-04 — Criar conta e comprar na hora

## História

Como compradora, quero me cadastrar com CPF ou CNPJ e já poder comprar, sem esperar aprovação.

## Atores

- Visitante
- Cliente
- Equipe, sem etapa de aprovação

## Pré-condições

- A visitante ainda não tem conta com o mesmo e-mail ou documento.

## Regras

- Aceita pessoa física com CPF válido.
- Aceita pessoa jurídica com CNPJ válido.
- Documento inválido impede o cadastro.
- E-mail ou documento já cadastrado impede nova conta.
- A senha é gravada com hash.
- A conta nasce ativa, com role `CUSTOMER`.
- Não existe status pendente de aprovação.
- Depois do cadastro, a sessão JWT é criada.

## Fluxo principal

1. A compradora abre `/cadastro`.
2. Informa nome, e-mail, senha, WhatsApp, tipo de documento e documento.
3. O frontend chama `POST /api/auth/register`.
4. O backend valida, cria a conta ativa e devolve JWT.
5. A compradora segue para a sacola ou o checkout.

## Fluxos alternativos

- Já tem conta: usa `/entrar` e `POST /api/auth/login`.
- Dados inválidos: a API retorna 400 com os campos recusados.
- Credencial inválida no login: a API retorna 401.

## Critérios de aceite

```gherkin
Cenário: Cadastro com CPF libera compra
  Dado uma visitante com CPF válido
  Quando ela conclui o cadastro
  Então a conta fica ativa
  E ela recebe um token
  E consegue acessar o checkout

Cenário: Cadastro com CNPJ libera compra
  Dado uma visitante com CNPJ válido
  Quando ela conclui o cadastro
  Então a conta fica ativa sem aprovação da equipe

Cenário: CPF inválido
  Quando a visitante envia um CPF inválido
  Então o cadastro é recusado
```

## Contrato da API

`POST /api/auth/register`

```json
{
  "name": "Maria Silva",
  "email": "maria@email.com",
  "password": "senha-forte",
  "whatsapp": "92999999999",
  "documentType": "CPF",
  "document": "00000000000"
}
```

Resposta 201:

```json
{
  "token": "jwt",
  "user": {
    "id": "uuid",
    "name": "Maria Silva",
    "email": "maria@email.com",
    "role": "CUSTOMER"
  }
}
```

`POST /api/auth/login`

```json
{
  "email": "maria@email.com",
  "password": "senha-forte"
}
```

## Dados

- `users.name`
- `users.email`
- `users.password_hash`
- `users.whatsapp`
- `users.document_type`
- `users.document`
- `users.role`
- `users.active`

## Interface

- Rotas: `/cadastro` e `/entrar`
- Interceptor envia `Authorization: Bearer`

## Arquitetura

- Casos de uso: `RegisterCustomerUseCase`, `LoginUseCase`
- Domínio: `Cpf`, `Cnpj`
- Porta: `UserRepository`, `PasswordHasher`, `TokenIssuer`

## Dependências

- Nenhuma HU de catálogo é obrigatória para cadastrar

## Fora desta HU

- Recuperação de senha
- Login social
- Aprovação cadastral

## Pronto quando

- Conta nova com CPF ou CNPJ compra no mesmo fluxo.
- Os cenários de aceite passam.
