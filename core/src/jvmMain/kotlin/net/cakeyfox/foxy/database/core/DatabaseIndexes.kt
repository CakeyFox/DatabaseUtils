package net.cakeyfox.foxy.database.core

import com.mongodb.MongoCommandException
import com.mongodb.client.model.IndexOptions
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import kotlinx.coroutines.flow.toList
import mu.KotlinLogging
import org.bson.Document

internal object DatabaseIndexes {
    private val logger = KotlinLogging.logger {}

    private data class IndexSpec(
        val collection: String,
        val name: String,
        val keys: Document,
        val unique: Boolean = false
    )

    private const val INDEX_OPTIONS_CONFLICT = 85
    private const val INDEX_KEY_SPECS_CONFLICT = 86

    private val specs = listOf(
        // users
        IndexSpec("users", "users_balance_desc", Document("userCakes.balance", -1)),
        IndexSpec("users", "users_vote_count_desc", Document("voteCount", -1)),
        IndexSpec("users", "users_last_daily", Document("userCakes.lastDaily", 1)),
        IndexSpec("users", "users_vote_reminder", Document("notifiedForVote", 1).append("lastVote", 1)),

        // marriages
        IndexSpec("marriages", "marriages_first_user", Document("firstUser.id", 1)),
        IndexSpec("marriages", "marriages_second_user", Document("secondUser.id", 1)),

        // keys
        IndexSpec("keys", "keys_key", Document("key", 1)),
        IndexSpec("keys", "keys_owned_by", Document("ownedBy", 1)),
        IndexSpec("keys", "keys_used_by", Document("usedBy", 1)),

        // commands
        IndexSpec("commands", "commands_name", Document("name", 1)),

        // cases
        IndexSpec("cases", "cases_guild_case", Document("guildId", 1).append("caseId", 1)),
        IndexSpec("cases", "cases_guild_members", Document("guildId", 1).append("members", 1)),

        // guilds
        IndexSpec("guilds", "guilds_left_at", Document("leftAt", 1)),
        IndexSpec("guilds", "guilds_youtube_channel", Document("followedYouTubeChannels.channelId", 1)),
        IndexSpec("guild_errors", "guild_errors_guild_id", Document("guildId", 1)),
        IndexSpec("guild_errors", "guild_errors_guild_created", Document("guildId", 1).append("createdAt", -1)),

        // checkout / store
        IndexSpec("checkoutlists", "checkouts_user_approved", Document("userId", 1).append("isApproved", 1)),
        IndexSpec("checkoutlists", "checkouts_id_approved", Document("checkoutId", 1).append("isApproved", 1)),
        IndexSpec("storeitems", "store_items_item_id", Document("itemId", 1)),

        // profile catalogues
        IndexSpec("backgrounds", "backgrounds_id", Document("id", 1)),
        IndexSpec("backgrounds", "backgrounds_inactive", Document("inactive", 1)),
        IndexSpec("layouts", "layouts_id", Document("id", 1)),
        IndexSpec("layouts", "layouts_inactive", Document("inactive", 1)),
        IndexSpec("decorations", "decorations_id", Document("id", 1)),
        IndexSpec("decorations", "decorations_inactive", Document("inactive", 1)),
        IndexSpec("dailystores", "daily_stores_id", Document("id", 1)),

        // youtube webhooks
        IndexSpec("youtubeWebhooks", "youtube_webhooks_channel_id", Document("channelId", 1))
    )

    suspend fun ensure(database: MongoDatabase) {
        val existingKeys = mutableMapOf<String, MutableSet<String>>()

        specs.map { it.collection }.distinct().forEach { collectionName ->
            existingKeys[collectionName] = readExistingKeyPatterns(database, collectionName)
        }

        var created = 0
        var skipped = 0
        var failed = 0

        for (spec in specs) {
            val signature = spec.keys.toJson()
            val collectionKeys = existingKeys.getOrPut(spec.collection) { mutableSetOf() }

            if (signature in collectionKeys) {
                skipped++
                continue
            }

            try {
                database.getCollection<Document>(spec.collection).createIndex(
                    spec.keys,
                    IndexOptions().name(spec.name).unique(spec.unique)
                )

                collectionKeys.add(signature)
                created++
            } catch (e: MongoCommandException) {
                if (e.errorCode == INDEX_OPTIONS_CONFLICT || e.errorCode == INDEX_KEY_SPECS_CONFLICT) {
                    collectionKeys.add(signature)
                    skipped++
                } else {
                    failed++
                    logger.warn(e) { "Could not create index ${spec.name} on ${spec.collection}" }
                }
            } catch (e: Exception) {
                failed++
                logger.warn(e) { "Could not create index ${spec.name} on ${spec.collection}" }
            }
        }

        logger.info { "Database indexes: $created created, $skipped already present, $failed failed" }
    }

    private suspend fun readExistingKeyPatterns(
        database: MongoDatabase,
        collectionName: String
    ): MutableSet<String> {
        return try {
            database.getCollection<Document>(collectionName)
                .listIndexes()
                .toList()
                .mapNotNull { (it["key"] as? Document)?.toJson() }
                .toMutableSet()
        } catch (e: Exception) {
            logger.debug(e) { "Could not list indexes for $collectionName" }
            mutableSetOf()
        }
    }
}
