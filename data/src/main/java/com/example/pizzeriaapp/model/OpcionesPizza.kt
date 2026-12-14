package com.example.pizzeriaapp.model

object OpcionesPizza {

    val tipos = listOf(

        "Pepperoni con bordes de queso",

        "Margarita",

        "Hawaiana",

        "Vegetariana"
    )

    val tamanos = listOf(

        "Individual",

        "Mediana",

        "Familiar"
    )

    val ingredientes = listOf(

        "Salsa de tomate",

        "Queso",

        "Pepperoni",

        "Jamón",

        "Piña",

        "Champiñones",

        "Aceitunas",

        "Cebolla",

        "Pimentón",

        "Tomate",

        "Albahaca"
    )

    fun ingredientesPredeterminados(
        tipoPizza: String
    ): List<String> {

        return when (tipoPizza) {

            "Pepperoni con bordes de queso" ->

                listOf(
                    "Salsa de tomate",
                    "Queso",
                    "Pepperoni"
                )

            "Margarita" ->

                listOf(
                    "Salsa de tomate",
                    "Queso",
                    "Tomate",
                    "Albahaca"
                )

            "Hawaiana" ->

                listOf(
                    "Salsa de tomate",
                    "Queso",
                    "Jamón",
                    "Piña"
                )

            "Vegetariana" ->

                listOf(
                    "Salsa de tomate",
                    "Queso",
                    "Champiñones",
                    "Aceitunas",
                    "Cebolla",
                    "Pimentón"
                )

            else -> emptyList()
        }
    }
}