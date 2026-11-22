# API do Rota do Sabor

API em Python (FastAPI) com banco de dados. Guarda os 14 restaurantes e as reservas.
Local usa SQLite (arquivo); no Render usa PostgreSQL (variável `DATABASE_URL`).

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
.venv/Scripts/python -m pytest -q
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

As fotos continuam dentro do app (ligadas pelo `id` do restaurante).
Os restaurantes iniciais vêm de `app/seed_restaurantes.json` (extraídos de `DadosRestaurantes.kt`).
