RESERVA = {
    "email": "Ana@Exemplo.com",
    "restauranteId": "bargaco",
    "dia": "Hoje 28/11",
    "horario": "20:00",
    "mesa": "Mesa para 4 pessoas",
}


def test_saude(client):
    assert client.get("/saude").json()["status"] == "ok"


def test_lista_os_14_restaurantes_do_app(client):
    resposta = client.get("/restaurantes")
    assert resposta.status_code == 200
    ids = [r["id"] for r in resposta.json()]
    assert len(ids) == 14 and len(set(ids)) == 14
    assert "bargaco" in ids and "tokyoscafe" in ids


def test_filtra_por_categoria(client):
    pizzas = client.get("/restaurantes", params={"categoria": "pizza"}).json()
    assert pizzas and all(r["categoria"] == "PIZZA" for r in pizzas)
    assert client.get("/restaurantes", params={"categoria": "XYZ"}).status_code == 422


def test_restaurante_por_id_e_inexistente(client):
    r = client.get("/restaurantes/leite").json()
    assert r["nome"] == "Restaurante Leite" and r["bairro"] == "Santo Antônio"
    assert client.get("/restaurantes/nao-existe").status_code == 404


def test_opcoes_de_reserva_iguais_as_do_app(client):
    opcoes = client.get("/reservas/opcoes").json()
    assert opcoes["horarios"] == ["12:00", "13:00", "19:00", "20:00", "21:00"]
    assert len(opcoes["mesas"]) == 5 and opcoes["mesas"][-1]["lugares"] == 12


def test_cria_lista_e_cancela_reserva(client):
    criada = client.post("/reservas", json=RESERVA)
    assert criada.status_code == 201
    dados = criada.json()
    assert dados["restauranteNome"] == "Bargaço" and dados["pessoas"] == 4

    lista = client.get("/reservas", params={"email": "ana@exemplo.com"}).json()
    assert [r["id"] for r in lista] == [dados["id"]]

    assert client.delete(f"/reservas/{dados['id']}", params={"email": "ana@exemplo.com"}).status_code == 204
    assert client.get("/reservas", params={"email": "ana@exemplo.com"}).json() == []


def test_so_o_dono_da_reserva_cancela(client):
    reserva_id = client.post("/reservas", json=RESERVA).json()["id"]
    assert client.delete(f"/reservas/{reserva_id}", params={"email": "outra@pessoa.com"}).status_code == 404
    assert client.delete(f"/reservas/{reserva_id}", params={"email": "ana@exemplo.com"}).status_code == 204


def test_reserva_invalida_e_recusada(client):
    assert client.post("/reservas", json={**RESERVA, "horario": "03:00"}).status_code == 422
    assert client.post("/reservas", json={**RESERVA, "mesa": "Mesa gigante"}).status_code == 422
    assert client.post("/reservas", json={**RESERVA, "restauranteId": "fantasma"}).status_code == 404
