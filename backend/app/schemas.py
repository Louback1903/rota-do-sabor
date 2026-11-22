"""Formatos de entrada e saída da API. Os nomes dos campos seguem o app (Reserva.kt, Restaurante.kt)."""
from pydantic import BaseModel, ConfigDict, Field

# Iguais às opções fixas do app (OpcoesReserva em model/Reserva.kt)
CATEGORIAS = ["FRUTOS_DO_MAR", "NORDESTINA", "DOCERIA", "BAR", "PIZZA", "HAMBURGUER", "JAPONESA", "CAFE"]
HORARIOS = ["12:00", "13:00", "19:00", "20:00", "21:00"]


class Mesa(BaseModel):
    rotulo: str
    lugares: int


MESAS = [
    Mesa(rotulo="Mesa para 2 pessoas", lugares=2),
    Mesa(rotulo="Mesa para 4 pessoas", lugares=4),
    Mesa(rotulo="Mesa para 6 pessoas", lugares=6),
    Mesa(rotulo="Mesa para 8 pessoas", lugares=8),
    Mesa(rotulo="Espaço reservado (até 12)", lugares=12),
]


class OpcoesReserva(BaseModel):
    mesas: list[Mesa]
    horarios: list[str]


class RestauranteSaida(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    id: str
    nome: str
    categoria: str
    bairro: str
    endereco: str
    descricao: str


class ReservaEntrada(BaseModel):
    email: str = Field(min_length=3, max_length=120)
    restauranteId: str
    dia: str = Field(min_length=1, max_length=40)
    horario: str
    mesa: str


class ReservaSaida(BaseModel):
    id: int
    restauranteId: str
    restauranteNome: str
    dia: str
    horario: str
    mesa: str
    pessoas: int
