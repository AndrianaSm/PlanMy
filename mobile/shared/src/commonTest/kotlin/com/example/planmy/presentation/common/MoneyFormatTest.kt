package com.example.planmy.presentation.common

import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyFormatTest {
    @Test
    fun formatsSwissFrancsWithApostropheThousands() {
        assertEquals("CHF 30", money(30.0))
        assertEquals("CHF 1'800", money(1800.0))
        assertEquals("CHF 1'250'000", money(1_250_000.0))
    }

    @Test
    fun roundsToWholeFrancsAndKeepsTheSign() {
        assertEquals("CHF 1'801", money(1800.6))
        assertEquals("CHF -500", money(-500.0))
        assertEquals("CHF 0", money(0.0))
    }
}
