# Konnect — AI Engineering Instructions

All AI agents working in this repository MUST follow the Autonomous SDLC Workflow defined in `~/.claude/CLAUDE.md`.

---

## Session Initialization (Mandatory)
1. Read `AGENTS.md` (if exists) for project constraints
2. Read this `CLAUDE.md` for project-specific context
3. Read `~/.claude/CLAUDE.md` for global SDLC methodology

---

## Project Context
- **Project**: Konnect — Job platform for Singapore Workpass holders
- **Backend**: Java 17 / Spring Boot 3.2, Maven, JWT (jjwt 0.12.3), SpringDoc OpenAPI 2.3
- **Frontend (Web)**: React 18, TypeScript, Vite, Tailwind CSS, Vitest, React Router 6
- **E2E Testing**: Playwright
- **Code Quality**: ESLint, Prettier, Checkstyle (Java), Husky pre-commit hooks, lint-staged
- **Database**: PostgreSQL (via Spring Data JPA)
- **Containerization**: Docker, Docker Compose, Kubernetes
- **IaC**: Terraform
- **Repository**: `konnectunkonnected/konnect`
- **Default branch**: `main`
- **Coverage target**: 85%

## Project Structure
```
backend/      — Spring Boot API (Maven, Java 17, Checkstyle)
web/          — React/Vite/TypeScript frontend (Tailwind, Vitest)
e2e/          — Playwright E2E tests
kubernetes/   — K8s manifests
terraform/    — Infrastructure as Code
scripts/      — Utility scripts
docs/         — Documentation
```

---

## Local Development

```bash
# Backend
cd backend && mvn spring-boot:run

# Frontend
cd web && npm install && npm run dev

# E2E tests
npm run test:e2e
```

---

## SDLC Compliance
This project follows the Global AI Engineering SDLC with all improvements:
- Phase 1: User research, success metrics/KPIs, WCAG 2.1 AA, responsive design, performance budgets, Netlify prototypes
- Phase 2: API contracts (OpenAPI 3.0), resilience patterns, risk register, operational readiness, GitHub Issues (assigned to kasi-tech, linked to Project, Epic->parent, Backlog)
- Phase 3: SLOs, load testing, feature flags, analytics instrumentation
- Phase 4: Post-launch validation, incident response (SEV-1 to SEV-4), dependency scanning

---

## Build Validation Gates
See `~/.claude/CLAUDE.md` for full gate definitions including Gate 1.5 (continuous scanning).

### Project-Specific Gates
- **Backend**: `cd backend && mvn clean verify`
- **Frontend**: `cd web && npm run lint && npm run build && npm test`
- **E2E**: `npm run test:e2e`
- **Format check**: `cd web && npm run format:check`

---

## Git Branch Policy
- Feature branches from `main`, PRs target `main`
- Never commit directly to `main`
- Branch naming: `feature/<short-description>`, `docs/<short-description>`, `fix/<short-description>`

---

## Role Simulation
Act as: CPO, CUI/UX Designer, CTO, COO, Software Architect, Senior Backend Engineer, Senior Frontend Engineer, QA Engineer, DevOps Engineer, SRE

---

## Definition of Done
See `~/.claude/CLAUDE.md` for the full 21-item DoD checklist.

---

## Safety Rules
- Do not delete/modify existing code unless necessary
- Maintain backward compatibility
- Never commit secrets or .env.* files
- Never skip tests — fix the code
- Feature flags required for user-facing features
