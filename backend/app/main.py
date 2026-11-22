"""API do Rota do Sabor (FastAPI).

Rotas:
  GET    /saude                      - confere se a API está de pé
  GET    /restaurantes               - lista (filtro opcional ?categoria=PIZZA)
  GET    /restaurantes/{id}          - um restaurante
  GET    /reservas/opcoes            - mesas, horários e dias aceitos
  POST   /reservas                   - cria reserva
  GET    /reservas?email=...         - reservas de um usuário
  DELETE /reservas/{id}              - cancela reserva
Documentação interativa: /docs
"""
from contextlib import asynccontextmanager

from fastapi import Depends, FastAPI, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy import select
from sqlalchemy.orm import Session

from . import database as db
from .schemas import (
    CATEGORIAS,
    HORARIOS,
    MESAS,
    OpcoesReserva,
    ReservaEntrada,
    ReservaSaida,
    RestauranteSaida,
)


@asynccontextmanager
async def ciclo_de_vida(app: FastAPI):
    db.preparar_banco(db.engine)
    yield


app = FastAPI(title="Rota do Sabor API", version="1.1.0", lifespan=ciclo_de_vida)
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["GET", "POST", "DELETE"])


def sessao():
    with db.SessionLocal() as s:
        yield s


@app.get("/saude")
def saude():
    return {"status": "ok", "versao": app.version}


@app.get("/restaurantes", response_model=list[RestauranteSaida])
def listar_restaurantes(
    categoria: str | None = Query(None, description="Ex.: PIZZA, BAR, NORDESTINA"),
    s: Session = Depends(sessao),
):
    consulta = select(db.Restaurante).order_by(db.Restaurante.nome)
    if categoria:
        if categoria.upper() not in CATEGORIAS:
            raise HTTPException(422, f"Categoria inválida. Use uma de: {', '.join(CATEGORIAS)}")
        consulta = consulta.where(db.Restaurante.categoria == categoria.upper())
    return s.scalars(consulta).all()


@app.get("/restaurantes/{restaurante_id}", response_model=RestauranteSaida)
def obter_restaurante(restaurante_id: str, s: Session = Depends(sessao)):
    restaurante = s.get(db.Restaurante, restaurante_id)
    if restaurante is None:
        raise HTTPException(404, "Restaurante não encontrado")
    return restaurante


@app.get("/reservas/opcoes", response_model=OpcoesReserva)
def opcoes_de_reserva():
    return OpcoesReserva(mesas=MESAS, horarios=HORARIOS)


def _saida(reserva: db.Reserva, nome: str) -> ReservaSaida:
    return ReservaSaida(
        id=reserva.id,
        restauranteId=reserva.restaurante_id,
        restauranteNome=nome,
        dia=reserva.dia,
        horario=reserva.horario,
        mesa=reserva.mesa,
        pessoas=reserva.pessoas,
    )


@app.post("/reservas", response_model=ReservaSaida, status_code=201)
def criar_reserva(dados: ReservaEntrada, s: Session = Depends(sessao)):
    restaurante = s.get(db.Restaurante, dados.restauranteId)
    if restaurante is None:
        raise HTTPException(404, "Restaurante não encontrado")
    lugares = {m.rotulo: m.lugares for m in MESAS}
    if dados.mesa not in lugares:
        raise HTTPException(422, "Tipo de mesa inválido")
    if dados.horario not in HORARIOS:
        raise HTTPException(422, "Horário inválido")
    reserva = db.Reserva(
        email=dados.email.strip().lower(),
        restaurante_id=restaurante.id,
        dia=dados.dia,
        horario=dados.horario,
        mesa=dados.mesa,
        pessoas=lugares[dados.mesa],
    )
    s.add(reserva)
    s.commit()
    return _saida(reserva, restaurante.nome)


@app.get("/reservas", response_model=list[ReservaSaida])
def listar_reservas(email: str = Query(..., min_length=3), s: Session = Depends(sessao)):
    linhas = s.execute(
        select(db.Reserva, db.Restaurante.nome)
        .join(db.Restaurante, db.Restaurante.id == db.Reserva.restaurante_id)
        .where(db.Reserva.email == email.strip().lower())
        .order_by(db.Reserva.id)
    ).all()
    return [_saida(r, nome) for r, nome in linhas]


@app.delete("/reservas/{reserva_id}", status_code=204)
def cancelar_reserva(reserva_id: int, email: str = Query(..., min_length=3), s: Session = Depends(sessao)):
    reserva = s.get(db.Reserva, reserva_id)
    # Só quem fez a reserva cancela; para os outros, responde como se não existisse
    if reserva is None or reserva.email != email.strip().lower():
        raise HTTPException(404, "Reserva não encontrada")
    s.delete(reserva)
    s.commit()
