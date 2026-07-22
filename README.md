# dreamCart

E-commerce fullstack de estudo: API REST em **Spring Boot** com autenticação JWT, controle de acesso por papéis, upload de imagens e checkout com baixa de estoque, consumida por uma **SPA em React** com catálogo público, carrinho, perfil e painel administrativo.

## Screenshots

| Catálogo | Detalhe do produto |
|---|---|
| ![Catálogo](_assets/img1.png) | ![Detalhe do produto](_assets/img5.png) |

| Perfil e pedidos | Painel admin — visão geral |
|---|---|
| ![Perfil](_assets/img2.png) | ![Admin - visão geral](_assets/img3.png) |

| Painel admin — produtos |
|---|
| ![Admin - produtos](_assets/img4.png) |

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Tecnologias](#tecnologias)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Funcionalidades](#funcionalidades)
- [Como rodar o projeto](#como-rodar-o-projeto)
- [Usuários de teste](#usuários-de-teste-seed)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Scripts disponíveis](#scripts-disponíveis)
- [Documentação da API](#documentação-da-api)
- [Testes](#testes)

## Sobre o projeto

O **dreamCart** é dividido em dois projetos independentes que conversam via REST:

- **`api/`** — backend Spring Boot: modela produtos, categorias, usuários/papéis, carrinho, pedidos e imagens, com autenticação stateless via JWT e regras de autorização por endpoint (leitura pública de catálogo, escrita restrita a `ADMIN`, recursos de carrinho/pedido restritos ao próprio dono).
- **`web/`** — frontend React (SPA): catálogo público, carrinho, checkout, perfil com histórico de pedidos e um painel administrativo completo (produtos, categorias, pedidos, usuários), consumindo a API acima.

## Tecnologias

**Backend (`api/`)**
- Java 21 · Spring Boot 4 (Web, Security, Data JPA, Validation)
- MySQL 8 com migrations versionadas via Flyway
- Autenticação stateless com JWT (`jjwt`) + BCrypt
- MapStruct para mapeamento entre entidades e DTOs
- springdoc-openapi (Swagger UI)
- JUnit 5 + MockMvc para os testes de controller

**Frontend (`web/`)**
- React 19 + TypeScript · Vite
- React Router para as rotas da SPA
- TanStack Query para cache e sincronização com a API
- React Hook Form + Zod para validação de formulários
- Tailwind CSS + shadcn/ui (Radix UI) para os componentes de interface

## Estrutura do repositório

```
dreamCart/
├── api/                       # backend Spring Boot
│   └── src/main/java/com/matheustorres/dreamCart/
│       ├── api/                # controllers, DTOs, mappers, exceptions
│       ├── domain/              # modelos, repositórios, serviços, exceções de domínio
│       └── infra/               # segurança (JWT), OpenAPI, seed de dados de teste
├── web/                       # frontend React
│   └── src/
│       ├── app/                 # shell da aplicação: rotas, layout, contexto de UI
│       ├── features/            # um módulo por domínio (auth, products, cart, orders, admin...)
│       │   └── <domínio>/{types,api,hooks,schemas,pages,components}.ts(x)
│       ├── components/ui/       # componentes shadcn/ui
│       └── lib/                 # cliente HTTP, tema, utilitários
├── _assets/                   # screenshots usadas neste README
└── docker-compose.yaml        # MySQL local
```

## Funcionalidades

- **Catálogo público** — listagem paginada, busca por nome/marca e filtro por categoria, sem necessidade de login.
- **Detalhe de produto** — com imagem, descrição, estoque disponível e ação de adicionar ao carrinho.
- **Autenticação** — cadastro e login com JWT; usuários recebem a role `USER` por padrão.
- **Carrinho de compras** — adicionar item, alterar quantidade, remover, com criação automática do carrinho no primeiro uso.
- **Checkout** — fecha o carrinho, gera um pedido e dá baixa no estoque; falha com conflito se o carrinho estiver vazio ou o estoque for insuficiente.
- **Perfil** — edição de dados pessoais, troca de senha e histórico de pedidos do usuário logado.
- **Painel administrativo** (role `ADMIN`) — CRUD de produtos (com upload de imagem), categorias e usuários, além de listagem de pedidos com atualização de status.

## Como rodar o projeto

### Pré-requisitos

- Java 21+
- Node.js 20+
- Docker (para subir o MySQL) — ou uma instância MySQL 8 própria

### 1. Subir o banco de dados

```bash
docker compose up -d
```

Isso sobe um MySQL 8 em `localhost:3306` (usuário `root`, senha `rootpassword`, banco `dreamcart_db`).

### 2. Rodar o backend

```bash
cd api
./mvnw spring-boot:run
```

Ao subir, o Flyway aplica as migrations automaticamente e, **se o banco estiver vazio**, um seed popula categorias, produtos (com imagens de exemplo geradas) e dois usuários de teste — veja a seção [Usuários de teste](#usuários-de-teste-seed).

A API fica disponível em `http://localhost:8080` e o Swagger UI em `http://localhost:8080/swagger-ui.html`.

### 3. Rodar o frontend

```bash
cd web
cp .env.example .env
npm install
npm run dev
```

Acesse `http://localhost:5173`.

## Usuários de teste (seed)

| Perfil | E-mail | Senha |
|---|---|---|
| Admin | `admin@dreamcart.com` | `admin123` |
| Cliente | `cliente@dreamcart.com` | `cliente123` |

Esses usuários só são criados automaticamente se o banco estiver vazio na primeira subida do backend. Para recriá-los depois de já ter dados, resete o volume do MySQL (`docker compose down -v && docker compose up -d`) e suba o backend novamente.

## Variáveis de ambiente

**`api/src/main/resources/application.yaml`**

| Propriedade | Descrição | Padrão |
|---|---|---|
| `spring.datasource.*` | Conexão com o MySQL | `localhost:3306/dreamcart_db` |
| `security.jwt.secret-key` | Chave usada para assinar os tokens JWT | — |
| `security.jwt.expiration-ms` | Tempo de expiração do token | `86400000` (24h) |
| `security.cors.allowed-origins` | Origem(ns) liberada(s) para CORS | `http://localhost:5173` |

**`web/.env`** (copie de `web/.env.example`)

| Variável | Descrição | Padrão |
|---|---|---|
| `VITE_API_URL` | URL base da API consumida pelo frontend | `http://localhost:8080` |

## Scripts disponíveis

**Backend** (`api/`)

```bash
./mvnw spring-boot:run   # sobe a API em modo dev
./mvnw test               # roda a suíte de testes
```

**Frontend** (`web/`)

```bash
npm run dev       # servidor de desenvolvimento (Vite)
npm run build      # build de produção (verifica tipos + gera dist/)
npm run preview    # serve o build de produção localmente
npm run lint        # lint com oxlint
```

## Documentação da API

Com o backend rodando:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

## Testes

O backend conta com 172 testes (JUnit 5 + MockMvc) cobrindo controllers, segurança e regras de autorização por role:

```bash
cd api
./mvnw test
```
