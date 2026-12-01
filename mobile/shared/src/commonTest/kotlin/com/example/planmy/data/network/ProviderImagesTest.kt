package com.example.planmy.data.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProviderImagesTest {
    @Test
    fun placeholderUrlFallsBackToCategoryPhoto() {
        val url = ProviderImages.resolve("https://example.com/garden.jpg", "VENUE", providerId = 1)
        assertTrue(url!!.startsWith("https://images.unsplash.com/"))
    }

    @Test
    fun categoryIsCaseInsensitive() {
        assertEquals(ProviderImages.resolve(null, "CATERING", 2), ProviderImages.resolve(null, "catering", 2))
    }

    @Test
    fun providersInTheSameCategoryGetDifferentPhotos() {
        assertNotEquals(ProviderImages.resolve(null, "VENUE", 1), ProviderImages.resolve(null, "VENUE", 4))
        assertNotEquals(ProviderImages.resolve(null, "CATERING", 2), ProviderImages.resolve(null, "CATERING", 5))
        assertNotEquals(ProviderImages.resolve(null, "PHOTOGRAPHY", 3), ProviderImages.resolve(null, "PHOTOGRAPHY", 6))
    }

    @Test
    fun realBackendImageWins() {
        assertEquals("https://cdn.planmy.app/a.jpg", ProviderImages.resolve("https://cdn.planmy.app/a.jpg", "VENUE", 1))
    }

    @Test
    fun unknownCategoryWithoutImageIsNull() {
        assertNull(ProviderImages.resolve("https://example.com/x.jpg", "SOMETHING_NEW", 1))
        assertNull(ProviderImages.resolve(null, null, 1))
    }
}
