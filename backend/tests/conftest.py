import os
import tempfile

# Banco temporário só para os testes (precisa ser definido antes de importar a API)
_pasta = tempfile.mkdtemp()
os.environ["DATABASE_URL"] = f"sqlite:///{_pasta}/teste.db"

import pytest
from fastapi.testclient import TestClient

from app.main import app


@pytest.fixture()
def client():
    with TestClient(app) as c:
        yield c
