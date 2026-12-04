package com.example.myapplication.data

import com.example.myapplication.R
import com.example.myapplication.model.Category
import com.example.myapplication.model.Horario
import com.example.myapplication.model.Obra

// Fuente de datos del museo (catálogo estático). Los ViewModels la consumen.
object MuseumData {
    val categories = listOf(
        Category("🎨", "Pintura"),
        Category("🗿", "Escultura"),
        Category("🏺", "Arqueología"),
        Category("🎭", "Cultura popular")
    )

    val schedules = listOf(
        Horario("9:00 a. m.", 12),
        Horario("10:30 a. m.", 8),
        Horario("12:00 m.", 0),
        Horario("2:00 p. m.", 15),
        Horario("3:30 p. m.", 6),
        Horario("5:00 p. m.", 10)
    )

    // Término de búsqueda en la colección abierta de The Met para cada obra
    private val terminosMet = mapOf(
        1 to "Van Gogh",
        2 to "Leonardo da Vinci",
        3 to "Rodin",
        4 to "Aphrodite",
        5 to "Tutankhamun",
        6 to "Quimbaya"
    )

    fun terminoMet(obraId: Int): String = terminosMet[obraId] ?: ""

    val obras = listOf(
        Obra(
            imagen = R.drawable.noche_estrellada,
            titulo = "La noche estrellada",
            autor = "Vincent van Gogh",
            epoca = "1889 · Postimpresionismo",
            tecnica = "Óleo sobre lienzo",
            categoria = "Pintura",
            contexto = "Van Gogh la pintó en junio de 1889, mientras estaba internado voluntariamente en un asilo de Saint-Rémy-de-Provence, en Francia. La vista parte de la ventana de su habitación, pero el cielo en espiral y el pueblo nacen de su memoria y de su emoción más que de la realidad.",
            curiosidad = "El pueblo del primer plano no existía tal como aparece: Van Gogh lo inventó. Y aunque el cuadro es nocturno, lo pintó de día, en su cuarto de trabajo, recordando el cielo.",
            sala = "Sala 1",
            id = 1
        ),
        Obra(
            imagen = R.drawable.gioconda,
            titulo = "La Gioconda (Mona Lisa)",
            autor = "Leonardo da Vinci",
            epoca = "c. 1503–1519 · Renacimiento italiano",
            tecnica = "Óleo sobre tabla de álamo",
            categoria = "Pintura",
            contexto = "Se cree que retrata a Lisa Gherardini, esposa de un comerciante de seda de Florencia. Leonardo trabajó en ella durante años y la llevó consigo a Francia, donde hoy forma parte de las colecciones del Museo del Louvre.",
            curiosidad = "Fue robada en 1911 y estuvo desaparecida más de dos años; el escándalo la hizo famosa en todo el mundo. Su sonrisa difusa se logra con el sfumato: capas finísimas de pintura sin contornos marcados.",
            sala = "Sala 1",
            id = 2
        ),
        Obra(
            imagen = R.drawable.el_pensador,
            titulo = "El pensador",
            autor = "Auguste Rodin",
            epoca = "Concebida en 1880 · Escultura moderna",
            tecnica = "Bronce fundido",
            categoria = "Escultura",
            contexto = "Rodin la imaginó como la figura central de La puerta del Infierno, un portal inspirado en La divina comedia de Dante. Al principio representaba al poeta meditando frente al abismo; con el tiempo se convirtió en una obra independiente.",
            curiosidad = "Existen numerosos vaciados en bronce en museos y plazas de todo el mundo, así que una misma obra puede estar en muchos lugares a la vez.",
            sala = "Sala 2",
            id = 3
        ),
        Obra(
            imagen = R.drawable.venus_de_milo,
            titulo = "Venus de Milo",
            autor = "Alejandro de Antioquía (atribuida)",
            epoca = "c. 130–100 a. C. · Período helenístico",
            tecnica = "Mármol de Paros",
            categoria = "Escultura",
            contexto = "Fue hallada en 1820 por un campesino en la isla griega de Milos. Poco después llegó a Francia y desde entonces se exhibe en el Louvre. Probablemente representa a Afrodita, la diosa del amor.",
            curiosidad = "Nunca se encontraron sus brazos. Hay muchas teorías sobre qué sostenían, como una manzana o su propio vestido, pero sigue siendo un misterio.",
            sala = "Sala 2",
            id = 4
        ),
        Obra(
            imagen = R.drawable.mascara_tutankamon,
            titulo = "Máscara de Tutankamón",
            autor = "Artesanos del antiguo Egipto",
            epoca = "c. 1323 a. C. · Reino Nuevo",
            tecnica = "Oro con incrustaciones de lapislázuli y otras piedras",
            categoria = "Arqueología",
            contexto = "Cubría el rostro de la momia del joven faraón Tutankamón. Su tumba, en el Valle de los Reyes, fue descubierta en 1922 por el arqueólogo Howard Carter y es uno de los hallazgos más importantes de la egiptología.",
            curiosidad = "Pesa unos 10 kilos y la tumba que la protegía permaneció casi intacta durante más de 3.000 años.",
            sala = "Sala 3",
            id = 5
        ),
        Obra(
            imagen = R.drawable.poporo_quimbaya,
            titulo = "Poporo Quimbaya",
            autor = "Orfebres de la cultura Quimbaya",
            epoca = "c. 500–1000 d. C. · Colombia precolombina",
            tecnica = "Oro fundido a la cera perdida",
            categoria = "Arqueología",
            contexto = "Los quimbayas habitaron la región central de Colombia, en el valle del río Cauca. El poporo era un recipiente para guardar la cal que se mezclaba con hojas de coca en ceremonias y rituales, por eso se fabricaba con tanto cuidado.",
            curiosidad = "Se hacía con la técnica de la cera perdida: el orfebre modelaba la pieza en cera, la cubría de arcilla y, al calentarla, el oro fundido ocupaba el lugar de la cera.",
            sala = "Sala 3",
            id = 6
        )
    )
}
