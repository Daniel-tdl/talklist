# JTech TaskList — TODO List Full-Stack Multi-Usuário

Sistema completo de gerenciamento de tarefas multi-usuário com autenticação JWT, CRUD de listas e tarefas, dashboard com métricas e infraestrutura Docker.

## Visão Geral da Arquitetura

A aplicação segue uma arquitetura de três camadas orquestrada via Docker Compose:

```
┌─────────────────┐     ┌─────────────────────┐     ┌──────────────┐
│   Frontend      │────▶│     Backend          │────▶│  PostgreSQL  │
│   Vue 3 + Vuetify│     │  Spring Boot 3.5.5   │     │     16       │
│   (Nginx :80)   │     │  (Java 21 :8080)     │     │   (:5432)    │
└─────────────────┘     └─────────────────────┘     └──────────────┘
```

### Backend — Arquitetura Hexagonal

O backend segue rigorosamente o padrão de arquitetura hexagonal (Ports & Adapters), organizado em:

- **adapters/input** — Controllers REST e DTOs (Request/Response)
- **adapters/output** — Implementações dos ports de saída (JPA Adapters, Repositories, Entities)
- **application/core/domains** — Modelos de domínio puros (User, Tasklist, Task)
- **application/core/usecases** — Casos de uso com lógica de negócio
- **application/ports/input** — Interfaces de entrada (Input Gateways)
- **application/ports/output** — Interfaces de saída (Output Gateways)
- **config** — Configurações Spring (Security, CORS, Use Case wiring)

Cada operação CRUD segue o fluxo: `Controller → InputGateway → UseCase → OutputGateway → Adapter → Repository`

### Frontend — Vue 3 Composition API

- **views/** — Páginas (Login, Register, Dashboard, Tasklist, MainLayout)
- **components/** — Componentes reutilizáveis (AppBar, SideNav, ListItem, TaskItem, StatsCard, etc.)
- **stores/** — Pinia stores com persistência (auth, tasklist, task, dashboard)
- **services/** — Camada HTTP com Axios + interceptors para JWT e refresh automático
- **types/** — Interfaces TypeScript

## Stack Tecnológica

### Backend
| Tecnologia | Versão | Justificativa |
|---|---|---|
| Java | 21 | LTS com records, pattern matching e virtual threads |
| Spring Boot | 3.5.5 | Framework maduro com auto-configuração e ecossistema completo |
| Spring Security | 6.x | Autenticação/autorização robusta com filtros customizáveis |
| JJWT | 0.12.6 | Biblioteca padrão para geração e validação de JWT |
| Spring Data JPA | 3.x | Abstração de persistência com queries derivadas |
| PostgreSQL | 16 | Banco relacional robusto e performático |
| Lombok | — | Redução de boilerplate (getters, builders, constructors) |
| SpringDoc OpenAPI | 2.x | Documentação automática da API via Swagger UI |
| JUnit 5 + Mockito | — | Testes unitários e mocks para isolamento de dependências |

### Frontend
| Tecnologia | Versão | Justificativa |
|---|---|---|
| Vue 3 | 3.5.x | Framework reativo com Composition API e tree-shaking |
| TypeScript | 5.8.x | Tipagem estática para segurança e produtividade |
| Vuetify | 4.x | Componentes Material Design maduros e acessíveis |
| Pinia | 3.x | Store oficial do Vue com suporte a Composition API |
| pinia-plugin-persistedstate | 4.x | Persistência automática de estado no localStorage |
| Axios | 1.x | Cliente HTTP com interceptors para JWT e refresh |
| Vue Router | 4.x | Roteamento com guards de autenticação |
| Vitest | 3.x | Test runner rápido e nativo do ecossistema Vite |
| Vue Test Utils | 2.x | Utilitários oficiais para testes de componentes |

### Infraestrutura
| Tecnologia | Justificativa |
|---|---|
| Docker Compose | Orquestração de todos os serviços com um único comando |
| Nginx | Servidor web para SPA com proxy reverso para a API |
| Multi-stage builds | Imagens Docker otimizadas (build separado do runtime) |

## Como Rodar

### Pré-requisitos

- [Docker](https://www.docker.com/) e Docker Compose instalados

### Execução com Docker (recomendado)

```bash
# Na raiz do projeto
docker-compose up --build
```

Ou no Windows, basta executar:

```bash
start.bat
```

O script constrói as imagens, aguarda os serviços ficarem saudáveis e abre o navegador automaticamente.

| Serviço | URL |
|---|---|
| Frontend | http://localhost |
| Backend API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/doc/tasklist/v1/api.html |
| OpenAPI JSON | http://localhost:8080/doc/tasklist/v3/api-documents |
| Actuator | http://localhost:8080/actuator/health |

### Execução local (desenvolvimento)

#### Backend

```bash
cd jtech-tasklist-backend

# Requer PostgreSQL rodando na porta 5432 (ou use o docker-compose do composer/)
cd composer && docker-compose up -d && cd ..

./gradlew bootRun
```

#### Frontend

```bash
cd jtech-tasklist-frontend
npm install
npm run dev
```

O frontend roda em `http://localhost:5173` e faz proxy das requisições `/api` para o backend.

## Como Rodar os Testes

### Backend (JUnit 5 + Mockito + Spring Boot Test)

```bash
cd jtech-tasklist-backend
./gradlew test
```

Cobertura: 68 testes (unitários + integração) cobrindo autenticação, CRUD de listas e tarefas com validação de propriedade.

### Frontend (Vitest + Vue Test Utils)

```bash
cd jtech-tasklist-frontend
npx vitest --run
```

Cobertura: 54 testes cobrindo stores Pinia (auth, tasklist, task, dashboard) e componentes Vue (LoginView, RegisterView, DashboardView, TaskItem, TaskForm, StatsCard).

## Endpoints da API

### Autenticação (públicos)
| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/v1/auth/register` | Registro de usuário |
| POST | `/api/v1/auth/login` | Login (retorna JWT + refresh token) |
| POST | `/api/v1/auth/refresh` | Renovação de token |

### Listas (autenticados)
| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/v1/lists` | Listar listas do usuário |
| POST | `/api/v1/lists` | Criar lista |
| PUT | `/api/v1/lists/{id}` | Renomear lista |
| DELETE | `/api/v1/lists/{id}` | Excluir lista (cascata) |

### Tarefas (autenticados)
| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/v1/tasks?listId={uuid}` | Listar tarefas de uma lista |
| GET | `/api/v1/tasks/{id}` | Buscar tarefa por ID |
| POST | `/api/v1/tasks` | Criar tarefa |
| PUT | `/api/v1/tasks/{id}` | Atualizar tarefa |
| DELETE | `/api/v1/tasks/{id}` | Excluir tarefa |

## Estrutura de Pastas

```
├── docker-compose.yml              # Orquestração dos serviços
├── start.bat                       # Script de inicialização Windows
├── jtech-tasklist-backend/
│   ├── Dockerfile
│   ├── build.gradle
│   └── src/main/java/br/com/jtech/tasklist/
│       ├── adapters/
│       │   ├── input/controllers/  # REST Controllers
│       │   ├── input/protocols/    # Request/Response DTOs
│       │   └── output/             # JPA Adapters
│       │       └── repositories/   # Spring Data Repositories + Entities
│       ├── application/
│       │   ├── core/domains/       # Domain Models (User, Tasklist, Task)
│       │   ├── core/usecases/      # Business Logic
│       │   ├── ports/input/        # Input Gateway Interfaces
│       │   └── ports/output/       # Output Gateway Interfaces
│       └── config/
│           ├── infra/security/     # JWT, SecurityConfig, CORS
│           ├── infra/exceptions/   # Global Exception Handler
│           └── usecases/           # Use Case Spring Configs
├── jtech-tasklist-frontend/
│   ├── Dockerfile
│   ├── nginx.conf                  # Nginx config (SPA + proxy reverso)
│   └── src/
│       ├── views/                  # Pages (Login, Register, Dashboard, etc.)
│       ├── components/             # Reusable components (AppBar, SideNav, etc.)
│       ├── stores/                 # Pinia stores (auth, tasklist, task, dashboard)
│       ├── services/               # HTTP services (Axios + interceptors)
│       ├── types/                  # TypeScript interfaces
│       └── router/                 # Vue Router + auth guards
```

## Decisões Técnicas

1. **Arquitetura Hexagonal** — Escolhida para isolar a lógica de negócio de frameworks e infraestrutura. Os use cases não dependem de Spring, JPA ou HTTP — acessam tudo via interfaces (ports). Isso facilita testes unitários com mocks e permite trocar implementações sem alterar o core.

2. **JWT com Refresh Token** — Access token de curta duração (15 min) + refresh token de longa duração (7 dias). O frontend renova automaticamente via interceptor Axios, sem interrupção para o usuário. Tokens expirados/inválidos resultam em redirect para login.

3. **Validação de Propriedade** — Todos os endpoints de listas e tarefas validam que o recurso pertence ao usuário autenticado (extraído do JWT). Tentativas de acesso a recursos de outros usuários retornam 403.

4. **Pinia com Persistência** — Estado de autenticação e cache de dados persistidos no localStorage via `pinia-plugin-persistedstate`. Permite manter a sessão entre recarregamentos de página.

5. **Vuetify 4 com Auto-Import** — O `vite-plugin-vuetify` faz tree-shaking automático, importando apenas os componentes usados. Resultado: bundle JS principal de ~205 kB (gzipped ~79 kB).

6. **Docker Multi-Stage Builds** — Imagens de build (Gradle/Node) separadas das imagens de runtime (JRE/Nginx), resultando em imagens finais menores e mais seguras.

7. **Healthchecks e depends_on** — PostgreSQL e backend possuem healthchecks configurados. O `docker-compose` usa `condition: service_healthy` para garantir ordem de inicialização correta.

## Melhorias e Roadmap

- **Paginação** — Implementar paginação nos endpoints de listagem para suportar grandes volumes de dados
- **WebSocket** — Notificações em tempo real quando tarefas são criadas/atualizadas por outros dispositivos
- **Refresh Token Rotation** — Invalidar refresh tokens antigos após uso para maior segurança
- **Rate Limiting** — Proteção contra brute force nos endpoints de autenticação
- **CI/CD** — Pipeline com GitHub Actions para build, testes e deploy automático
- **Cobertura de Testes** — Adicionar testes E2E com Playwright/Cypress
- **Internacionalização (i18n)** — Suporte a múltiplos idiomas na interface
- **Dark Mode** — Tema escuro já suportado pelo Vuetify, falta toggle na interface
- **Drag & Drop** — Reordenação de tarefas e listas via arrastar e soltar
