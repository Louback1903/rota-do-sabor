# API do catálogo (restaurantes)

API em Python (FastAPI) com banco de dados. Entrega ao app a lista dos 14 restaurantes.
Local usa SQLite (arquivo); no Render usa PostgreSQL (variável `DATABASE_URL`).

- No ar (Render): https://rota-do-sabor-api.onrender.com (rotas testáveis em `/docs`).
- Cadeira: Configuração e Manutenção de Sistemas Cloud (segunda) — deploy em [docs/segunda/DEPLOY.md](../docs/segunda/DEPLOY.md).
- No app: `RestauranteRepository` (`GET /restaurantes`, com cache no SQLite do aparelho).

## Rodar no seu computador
```bash
cd backend
python -m venv .venv
.venv/Scripts/python -m pip install -r requirements-dev.txt   # Windows (Git Bash)
.venv/Scripts/python -m uvicorn app.main:app --reload --port 8000
```
Abra http://localhost:8000/docs para ver e testar todas as rotas.

## Testes
```bash
.venv/Scripts/python -m pytest -q   # 8 testes
```

## Rotas
| Método | Rota | Para quê |
|---|---|---|
| GET | `/saude` | conferir se a API está no ar |
| GET | `/restaurantes` (`?categoria=PIZZA`) | lista de restaurantes |
| GET | `/restaurantes/{id}` | um restaurante |
| GET | `/reservas/opcoes` | mesas e horários aceitos |
| POST | `/reservas` | criar reserva |
| GET | `/reservas?email=...` | reservas de um usuário |
| DELETE | `/reservas/{id}?email=...` | cancelar (só quem reservou) |

As rotas `/reservas` desta API são da versão 1.1.0. Desde a 2.1.0 o app reserva pelo serviço de reservas distribuído ([backend-sd](../backend-sd/README.md)); elas ficaram aqui por compatibilidade.

As fotos continuam dentro do app (ligadas pelo `id` do restaurante).
Os restaurantes iniciais vêm de `app/seed_restaurantes.json` (extraídos de `DadosRestaurantes.kt`).
