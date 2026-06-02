package com.example.nobelapi.data

import com.example.nobelapi.domain.model.Laureate
import com.example.nobelapi.domain.model.NobelPrize

object InMemoryDataStore {
    val validUsers = mapOf(
        "admin" to "password",
        "alice" to "secret"
    )

    val prizes: List<NobelPrize> = listOf(
        NobelPrize(
            year = "2021",
            category = "physics",
            laureates = listOf(
                Laureate(
                    id = "1001",
                    fullName = "Syukuro Manabe",
                    motivation = "\"for the physical modelling of Earth’s climate, quantifying variability and reliably predicting global warming\"",
                    share = 2
                ),
                Laureate(
                    id = "1002",
                    fullName = "Klaus Hasselmann",
                    motivation = "\"for the physical modelling of Earth’s climate, quantifying variability and reliably predicting global warming\"",
                    share = 2
                )
            )
        ),
        NobelPrize(
            year = "2020",
            category = "chemistry",
            laureates = listOf(
                Laureate(
                    id = "2001",
                    fullName = "Emmanuelle Charpentier",
                    motivation = "\"for the development of a method for genome editing\"",
                    share = 2
                ),
                Laureate(
                    id = "2002",
                    fullName = "Jennifer A. Doudna",
                    motivation = "\"for the development of a method for genome editing\"",
                    share = 2
                )
            )
        ),
        NobelPrize(
            year = "2019",
            category = "literature",
            laureates = listOf(
                Laureate(
                    id = "3001",
                    fullName = "Peter Handke",
                    motivation = "\"for an influential work that with linguistic ingenuity has explored the periphery and the specificity of human experience\"",
                    share = 1
                )
            )
        )
    )
}