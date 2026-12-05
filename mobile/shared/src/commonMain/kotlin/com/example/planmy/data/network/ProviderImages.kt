package com.example.planmy.data.network

/**
 * Provider photos. The backend seeds placeholder URLs (example.com) that don't resolve, so until
 * real images are stored we show a free Unsplash photo from the provider's category. Each provider
 * gets its own photo (picked by id), and a real image URL from the backend always wins.
 */
internal object ProviderImages {
    private const val UNSPLASH_PARAMS = "?w=1000&q=80&auto=format&fit=crop"

    private val venue = listOf(
        "photo-1665607437981-973dcd6a22bb", // garden with long dinner tables
        "photo-1768851142332-75f3d1b47452", // bright banquet hall
        "photo-1780337092493-cb54156c9546", // rustic dining room
        "photo-1769812344099-8e52466aea8e", // tables with white flowers and candles
    )
    private val catering = listOf(
        "photo-1577906096429-f73c2c312435", // canapés on a silver plate
        "photo-1767096088529-1ba1ecc457ee", // appetizers and wine
        "photo-1576842546422-60562b9242ae", // grazing table
        "photo-1767096088534-a000c3501c3a", // buffet spread
    )
    private val photography = listOf(
        "photo-1769635177236-116c95222fab", // photographer with a couple in Venice
        "photo-1611550287705-7ff8b459c8eb", // camera on the groomsmen
        "photo-1629756048377-09540f52caa1", // wedding videographer
        "photo-1756143058493-2d14887e41e6", // couple on a mountain overlook
    )
    private val decor = listOf("photo-1511795409834-ef04bbd61622", "photo-1519225421980-715cb0215aed")
    private val music = listOf("photo-1541126274323-dbac58d14741", "photo-1758810409996-583f3bad7d51")
    private val flowers = listOf("photo-1595467959554-9ffcbf37f10f", "photo-1469371670807-013ccf25f16a")

    private val byCategory: Map<String, List<String>> = mapOf(
        "VENUE" to venue,
        "CATERING" to catering,
        "PHOTOGRAPHY" to photography,
        "DECOR" to decor,
        "DECORATION" to decor,
        "MUSIC" to music,
        "DJ" to music,
        "FLOWERS" to flowers,
        "FLORIST" to flowers,
    )

    /** The backend URL when it is a real image, otherwise this provider's category photo (or null → icon placeholder). */
    fun resolve(imageUrl: String?, category: String?, providerId: Long): String? {
        imageUrl?.takeIf(::isRealImage)?.let { return it }
        val photos = category?.trim()?.uppercase()?.let(byCategory::get) ?: return null
        val photo = photos[(providerId % photos.size).toInt().let { if (it < 0) it + photos.size else it }]
        return "https://images.unsplash.com/$photo$UNSPLASH_PARAMS"
    }

    private fun isRealImage(url: String): Boolean {
        val host = url.substringAfter("://", "").substringBefore('/').substringBefore(':').lowercase()
        return url.startsWith("http") && host.isNotEmpty() && host != "example.com" && !host.endsWith(".example.com")
    }
}
