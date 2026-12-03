package net.cakeyfox.foxy.database.common.data.guild

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import net.cakeyfox.foxy.database.common.data.MongoDateSerializer

@Serializable
data class GuildErrors(
    val guildId: String,
    val errorCode: Int? = 0,
    val affectedMembers: List<String>? = emptyList(),
    val message: String? = null,
    val requiredPermission: String? = null,
    val action: String? = null,
    @Serializable(with = MongoDateSerializer::class)
    val createdAt: Instant? = null,
)
