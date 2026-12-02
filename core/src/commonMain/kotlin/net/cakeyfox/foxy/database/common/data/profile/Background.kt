package net.cakeyfox.foxy.database.data.profile

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import net.cakeyfox.foxy.database.common.data.MongoDateSerializer

@Serializable
data class Background(
    val id: String,
    val name: String,
    val cakes: Int? = 0,
    val filename: String,
    val description: String? = null,
    val author: String? = null,
    val inactive: Boolean = false,
    val rarity: String = "COMMON",
    val collection: String? = null,
    val limitedEdition: Boolean = false,
    @Serializable(with = MongoDateSerializer::class)
    val releaseDate: Instant? = null
)