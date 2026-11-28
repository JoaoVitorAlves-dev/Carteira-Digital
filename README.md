# Carteira Digital

API REST de carteira digital inspirada em sistemas de pagamentos, desenvolvida com Java 21 e Spring Boot. O projeto contempla gerenciamento de usuários, carteiras, transações, chaves Pix, endereços e solicitações de estorno, com autenticação baseada em JWT e persistência relacional.

## Tecnologias

- Java 21
- Spring Boot 4.1.2
- Spring MVC
- Spring Data JPA
- Spring Security
- JWT (JJWT 0.12.6)
- PostgreSQL
- Flyway
- Maven
- Bean Validation
- BCrypt
- Actuator
- Testcontainers

## Funcionalidades

- Cadastro e autenticação de usuários.
- Autenticação stateless utilizando JWT.
- Refresh token com persistência e renovação.
- Proteção de senhas com BCrypt.
- Autorização baseada em roles.
- Gerenciamento de carteiras digitais.
- Gerenciamento de endereços.
- Cadastro e gerenciamento de chaves Pix.
- Gerenciamento de transações.
- Solicitação e gerenciamento de estornos.
- Paginação com Spring Data.
- Migrações de banco de dados com Flyway.

## Arquitetura

Organização em camadas para separar responsabilidades:

```
src/main/java/com/alves/picpay
├── config       # Configuração de segurança e filtros JWT
├── controller   # Endpoints REST
├── domain       # Entidades e enums
├── dto
│   ├── request  # DTOs de entrada
│   └── response # DTOs de saída
├── mapper       # Conversão entre entidades e DTOs
├── repository   # Repositórios de persistência
└── service      # Regras de negócio
```

## Autenticação

A API utiliza JWT para autenticar requisições. Envie o access token no cabeçalho das requisições protegidas:

```
Authorization: Bearer <access_token>
```

O login retorna tokens, e o refresh token é utilizado para renovar a autenticação.

## Endpoints

As rotas são agrupadas pelo prefixo `/picpay`.

### Autenticação — `/picpay/auth`

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/picpay/auth/register` | Cadastro de usuário | Público |
| POST | `/picpay/auth/login` | Autenticação | Público |
| POST | `/picpay/auth/refresh` | Renovação de tokens | Público |
| GET | `/picpay/auth/list` | Listagem de usuários | ADMIN |
| DELETE | `/picpay/auth/delete` | Remoção de refresh token | Configurado como público |

### Carteiras — `/picpay/carteira`

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/picpay/carteira/create` | Criar carteira | Autenticado |
| GET | `/picpay/carteira/list` | Listar carteiras | ADMIN |
| PUT | `/picpay/carteira/update?id={id}` | Atualizar carteira | Autenticado |
| DELETE | `/picpay/carteira/delete?id={id}` | Excluir carteira | Autenticado |

### Endereços — `/picpay/endereco`

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/picpay/endereco/create` | Criar endereço | Autenticado |
| GET | `/picpay/endereco/list` | Listar endereços | Autenticado |
| PUT | `/picpay/endereco/update?id={id}` | Atualizar endereço | Autenticado |
| DELETE | `/picpay/endereco/delete?id={id}` | Excluir endereço | Autenticado |

### Chaves Pix — `/picpay/chavepix`

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/picpay/chavepix/create` | Criar chave Pix | Autenticado |
| GET | `/picpay/chavepix/list` | Listar chaves Pix | ADMIN |
| PUT | `/picpay/chavepix/update?id={id}` | Atualizar chave Pix | Autenticado |
| DELETE | `/picpay/chavepix/delete?id={id}` | Excluir chave Pix | Autenticado |

### Transações — `/picpay/transacao`

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/picpay/transacao/create` | Criar transação | Autenticado |
| GET | `/picpay/transacao/list` | Listar transações | ADMIN |
| PUT | `/picpay/transacao/update?id={id}` | Atualizar transação | Autenticado |
| DELETE | `/picpay/transacao/delete?id={id}` | Excluir transação | Autenticado |

### Estornos — `/picpay/estorno`

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/picpay/estorno/create` | Criar solicitação de estorno | Autenticado |
| GET | `/picpay/estorno/list` | Listar estornos | ADMIN |
| PUT | `/picpay/estorno/update?id={id}` | Atualizar estorno | Autenticado |
| DELETE | `/picpay/estorno/delete?id={id}` | Excluir estorno | Autenticado |

> As permissões acima refletem os matchers e a estrutura dos controllers atualmente presentes no código. A implementação das regras de negócio e autorização por recurso deve ser revisada antes de utilizar a API em produção.

## Paginação

Os endpoints de listagem recebem parâmetros de paginação do Spring Data:

```
?page=0&size=10
```

Exemplo:

```
GET /picpay/carteira/list?page=0&size=10
```

## Exemplos de requisição

### Cadastro de usuário

`POST /picpay/auth/register`

```json
{
  "username": "usuario",
  "password": "senhaSegura",
  "cpf": "12345678900",
  "email": "usuario@example.com"
}
```

### Login

`POST /picpay/auth/login`

```json
{
  "username": "usuario",
  "password": "senhaSegura"
}
```

### Criar carteira

`POST /picpay/carteira/create`

```json
{
  "usuarioId": "ID_DO_USUARIO",
  "saldo": 0,
  "status": "ATIVA"
}
```

> Os exemplos são ilustrativos. Os campos e valores válidos devem ser confirmados com os DTOs e enums atuais do projeto.

## Configuração e execução

### Pré-requisitos

- Java 21
- PostgreSQL
- Maven (ou Maven Wrapper)

### Clone o repositório

```bash
git clone https://github.com/JoaoVitorAlves-dev/Carteira-Digital.git
cd Carteira-Digital
```

### Configuração do banco de dados

Crie um banco PostgreSQL e configure as variáveis de conexão no arquivo `src/main/resources/application.properties`.

Não mantenha credenciais reais ou segredos JWT no repositório. Utilize variáveis de ambiente ou arquivos locais não versionados.

### Execute a aplicação

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```bat
mvnw.cmd spring-boot:run
```

## Testes

O projeto inclui dependências de teste para Spring Boot, JPA, Security, Validation, MVC, Flyway e Testcontainers com PostgreSQL, preparando o ambiente para testes automatizados de integração.

## Objetivo

Projeto desenvolvido para praticar construção de APIs backend com Java e Spring Boot, autenticação e autorização, persistência relacional, transações, DTOs, arquitetura em camadas e gerenciamento de operações de uma carteira digital.

## Autor

João Vitor Alves

[GitHub](https://github.com/JoaoVitorAlves-dev)
