"""Banco de dados da API do Rota do Sabor.

Local: SQLite (arquivo rotadosabor.db). No Render: PostgreSQL, pela variável DATABASE_URL.
"""
import json
import os
from pathlib import Path

from sqlalchemy import ForeignKey, create_engine, select
from sqlalchemy.orm import DeclarativeBase, Mapped, Session, mapped_column, sessionmaker

SEED = Path(__file__).parent / "seed_restaurantes.json"


def url_do_banco() -> str:
    url = os.getenv("DATABASE_URL", "sqlite:///./rotadosabor.db")
    # O Render entrega "postgres://..."; o SQLAlchemy quer "postgresql+psycopg://..."
    if url.startswith("postgres://"):
        url = url.replace("postgres://", "postgresql+psycopg://", 1)
    elif url.startswith("postgresql://"):
        url = url.replace("postgresql://", "postgresql+psycopg://", 1)
    return url


def criar_engine(url: str | None = None):
    url = url or url_do_banco()
    args = {"check_same_thread": False} if url.startswith("sqlite") else {}
    return create_engine(url, connect_args=args, pool_pre_ping=True)


class Base(DeclarativeBase):
    pass


class Restaurante(Base):
    __tablename__ = "restaurantes"

    id: Mapped[str] = mapped_column(primary_key=True)
    nome: Mapped[str]
    categoria: Mapped[str]
    bairro: Mapped[str]
    endereco: Mapped[str]
    descricao: Mapped[str]


class Reserva(Base):
    __tablename__ = "reservas"

    id: Mapped[int] = mapped_column(primary_key=True, autoincrement=True)
    email: Mapped[str] = mapped_column(index=True)
    restaurante_id: Mapped[str] = mapped_column(ForeignKey("restaurantes.id"))
    dia: Mapped[str]
    horario: Mapped[str]
    mesa: Mapped[str]
    pessoas: Mapped[int]


def preparar_banco(engine) -> None:
    """Cria as tabelas e, se a tabela de restaurantes estiver vazia, carrega os 14 do app."""
    Base.metadata.create_all(engine)
    with Session(engine) as sessao:
        if sessao.scalars(select(Restaurante).limit(1)).first() is None:
            for item in json.loads(SEED.read_text(encoding="utf-8")):
                sessao.add(Restaurante(**item))
            sessao.commit()


engine = criar_engine()
SessionLocal = sessionmaker(bind=engine, expire_on_commit=False)
