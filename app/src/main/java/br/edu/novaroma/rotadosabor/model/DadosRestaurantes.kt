package br.edu.novaroma.rotadosabor.model

// LISTA DE RESTAURANTES — "banco de dados" fixo do app (lugares reais de Recife)
// → lida por AppNavigation e repassada a Home, Busca, Favoritos, Detalhes e Reservar
object DadosRestaurantes {
    val lista = listOf(
        Restaurante(
            id = "bargaco",
            nome = "Bargaço",
            categoria = Categoria.FRUTOS_DO_MAR,
            bairro = "Recife Antigo",
            endereco = "Cais de Santa Rita, 46 - Recife Antigo, Recife - PE",
            descricao = "Um dos restaurantes mais tradicionais da região, famoso pelos peixes e " +
                "frutos do mar frescos."
        ),
        Restaurante(
            id = "leite",
            nome = "Restaurante Leite",
            categoria = Categoria.FRUTOS_DO_MAR,
            bairro = "Santo Antônio",
            endereco = "Praça Joaquim Nabuco, 147 - Santo Antônio, Recife - PE",
            descricao = "Fundado em 1882, é o restaurante mais antigo em funcionamento do Brasil, " +
                "com pratos de peixe e frutos do mar e a clássica sobremesa cartola."
        ),
        Restaurante(
            id = "parraxaxa",
            nome = "Parraxaxá",
            categoria = Categoria.NORDESTINA,
            bairro = "Boa Viagem",
            endereco = "Av. Fernando Simões Barbosa, 1200 - Boa Viagem, Recife - PE",
            descricao = "Valoriza a culinária nordestina, com pratos à base de frutos do mar e " +
                "muito sabor regional."
        ),
        Restaurante(
            id = "tiopepe",
            nome = "Tio Pepe",
            categoria = Categoria.NORDESTINA,
            bairro = "Boa Viagem",
            endereco = "Rua Almirante Tamandaré, 170 - Boa Viagem, Recife - PE",
            descricao = "Desde 1964 serve uma fusão de culinária nordestina tradicional com " +
                "toque contemporâneo."
        ),
        Restaurante(
            id = "bolodorolo",
            nome = "Sabor da Casa - Bolo de Rolo",
            categoria = Categoria.DOCERIA,
            bairro = "Guabiraba",
            endereco = "Estrada da Mumbeca, 2662 - Guabiraba, Recife - PE",
            descricao = "Tradição em bolo de rolo, o doce símbolo de Pernambuco, com camadas " +
                "finíssimas e recheio de goiabada."
        ),
        Restaurante(
            id = "mafua",
            nome = "Mafuá do Januário",
            categoria = Categoria.BAR,
            bairro = "Boa Viagem",
            endereco = "Rua Capitão Zuzinha, 184 - Boa Viagem, Recife - PE",
            descricao = "Mais de 90 rótulos de cerveja artesanal e petiscos regionais, como o " +
                "bolinho de feijoada."
        ),
        Restaurante(
            id = "magalhaespizza",
            nome = "Magalhães Pizza",
            categoria = Categoria.PIZZA,
            bairro = "Ipsep",
            endereco = "Rua Fernando Ferrari, 59 - Ipsep, Recife - PE",
            descricao = "Eleita uma das melhores pizzarias de Recife em festivais da categoria."
        ),
        Restaurante(
            id = "lupipizzeria",
            nome = "Lupi Pizzeria",
            categoria = Categoria.PIZZA,
            bairro = "Boa Viagem",
            endereco = "Rua José Domingues da Silva, 238 - Boa Viagem, Recife - PE",
            descricao = "Massa artesanal fina e crocante, num dos endereços mais premiados da " +
                "pizza recifense."
        ),
        Restaurante(
            id = "rockmyburger",
            nome = "Rock My Burger",
            categoria = Categoria.HAMBURGUER,
            bairro = "Campo Grande",
            endereco = "Rua Odorico Mendes, 434 - Campo Grande, Recife - PE",
            descricao = "Uma das hamburguerias mais lembradas por quem mora no Recife."
        ),
        Restaurante(
            id = "boibread",
            nome = "Boi Bread Burger",
            categoria = Categoria.HAMBURGUER,
            bairro = "Boa Viagem",
            endereco = "Rua Tenente Domingos de Brito, 1145 - Boa Viagem, Recife - PE",
            descricao = "Hambúrgueres artesanais num dos points mais concorridos de Boa Viagem."
        ),
        Restaurante(
            id = "kojima",
            nome = "Kojima",
            categoria = Categoria.JAPONESA,
            bairro = "Pina",
            endereco = "Rua Ondina, 141 - Pina, Recife - PE",
            descricao = "Clássico da comida japonesa no Recife, com mais de 25 anos de tradição."
        ),
        Restaurante(
            id = "yokocho",
            nome = "Yokocho Izakaya",
            categoria = Categoria.JAPONESA,
            bairro = "Torre",
            endereco = "Rua Padre Anchieta, 291 - Torre, Recife - PE",
            descricao = "Izakaya que recria um autêntico beco japonês logo na entrada do salão."
        ),
        Restaurante(
            id = "cafetao",
            nome = "Café Tão",
            categoria = Categoria.CAFE,
            bairro = "Casa Amarela",
            endereco = "Rua Amaro Lafayette, 47 - Casa Amarela, Recife - PE",
            descricao = "Cafeteria querida do bairro, com cafés especiais, bolos e ambiente " +
                "aconchegante."
        ),
        Restaurante(
            id = "tokyoscafe",
            nome = "Tokyo's Café",
            categoria = Categoria.CAFE,
            bairro = "Graças",
            endereco = "Av. Doutor Malaquias, 79 - Graças, Recife - PE",
            descricao = "Cafeteria tradicional do bairro das Graças, comandada pela família " +
                "Matsumoto desde os anos 1960."
        )
    )
}
