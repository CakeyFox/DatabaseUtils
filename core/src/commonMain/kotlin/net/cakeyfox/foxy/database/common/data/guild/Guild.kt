package net.cakeyfox.foxy.database.data.guild

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.cakeyfox.foxy.database.common.data.MongoDateSerializer

@Serializable
data class Guild(
    val _id: String,
    val guildAddedAt: Long? = Clock.System.now().toEpochMilliseconds(),
    @Serializable(with = MongoDateSerializer::class)
    val leftAt: Instant? = null,
    val GuildJoinLeaveModule: WelcomerModule = WelcomerModule(),
    val AutoRoleModule: AutoRoleModule = AutoRoleModule(),
    val antiRaidModule: AntiRaidModule = AntiRaidModule(),
    val guildSettings: GuildSettings = GuildSettings(),
    val inviteBlockerSettings: InviteBlockerSettings = InviteBlockerSettings(),
    val moderationUtils: ModerationUtils = ModerationUtils(),
    val followedYouTubeChannels: List<YouTubeChannel> = emptyList(),
    val musicSettings: MusicSettings = MusicSettings(),
    val reportSettings: ReportSettings = ReportSettings(),
    val dashboardLogs: List<DashboardLog> = emptyList(),
    val tempBans: List<TempBan> = emptyList(),
    val joinGateSettings: JoinGateModule = JoinGateModule(),
    val serverLogModule: ServerLogModule = ServerLogModule(),
    val registeredCases: Long? = 0,
    val guildAnalytics: Metrics = Metrics(),
    val strictMode: StrictMode = StrictMode(),
    val antiSelfbotModule: AntiSelfbotModule = AntiSelfbotModule(),
    val antiNukeModule: AntiNukeModule = AntiNukeModule(),
    val onboardingFinished: Boolean? = false,
 )

@Serializable
data class AntiSelfbotModule(
    val enableRoleHoneypot: Boolean = false,
    val enableChannelHoneypot: Boolean = false,
    val enableMessageHoneypot: Boolean = false,
    val roleHoneypotPunishment: String = "KICK",
    val channelHoneypotPunishment: String = "KICK",
    val messageHoneypotPunishment: String = "KICK",
    val roles: List<String> = emptyList(),
    val channels: List<String> = emptyList(),
)

@Serializable
data class StrictMode(
    val isEnabled: Boolean = false,
    val allowedRoles: List<String> = emptyList()
)
@Serializable
data class Metrics(
    val totalBlockedInvites: Long = 0,
    val totalBlockedSuspectedAccounts: Long = 0,
    val totalReportedMessages: Long = 0,
    val totalVerifiedMembers: Long = 0,
    val totalAddedRoles: Long = 0,
    val totalNotifiedVideos: Long = 0,
)

private object WebhookText {
    @Serializable
    private data class Payload(val content: String)

    fun contentJson(text: String): String = Json.encodeToString(Payload(text))
}

@Serializable
data class ReportSettings(
    val isEnabled: Boolean = false,
    val channelToSendReports: String = ""
)

@Serializable
data class InviteBlockerSettings(
    val isEnabled: Boolean = false,
    val channelsThatCanSendInvites: List<String>? = emptyList(),
    val rolesThatCanSendInvites: List<String>? = emptyList(),
    val blockDisboardInvites: Boolean = false,
    val allowInvitesFromThisServer: Boolean = false,
    val blockDiscordBotInvites: Boolean = false,
    val message: String? = WebhookText.contentJson("{@user}, você não pode enviar convites aqui!"),
    val blockProfileInvitesAutomodRuleId: String? = null
)

@Serializable
data class ModerationUtils(
    val channelToSendPunishments: String? = null,
    val sendPunishmentsToAChannel: Boolean = false,
    val customPunishmentMessage: String? = null,
    val customPunishmentDmMessage: String? = null,
    val sendPunishmentsToDm: Boolean? = false
)

@Serializable
data class TempBan(
    val userId: String,
    val reason: String,
    val bannedBy: String,
    @Serializable(with = MongoDateSerializer::class)
    val duration: Instant? = null,
)

@Serializable
data class ServerLogModule(
    val channelToSendLogs: String? = null,
    val channelToSendExpiredBans: String? = null,
    val sendExpiredBansLogs: Boolean? = false,
    val sendVoiceLogsToChannel: String? = null,
    val sendMessageDeleteLogsToChannel: String? = null,
    val sendMessageUpdateLogsToChannel: String? = null,
    val sendVoiceChannelLogs: Boolean? = false,
    val sendDeletedMessagesLogs: Boolean? = false,
    val sendUpdatedMessagesLogs: Boolean? = false
)

@Serializable
data class MusicSettings(
    val defaultVolume: Int = 35,
    val is247ModeEnabled: Boolean = false,
    val requestMusicChannel: String? = null,
    val announceNowPlaying: Boolean = true,
    val updateStageChannelTopic: Boolean = false,
)

@Serializable
data class PermissionOverrides(
    val overrides: List<PermissionOverride> = emptyList()
) {
    @Serializable
    data class PermissionOverride(
        val roleId: String,
        val commandName: String
    )
}

@Serializable
data class YouTubeChannel(
    val channelId: String,
    val notificationMessage: String? = WebhookText.contentJson("{channel.name} postou vídeo novo! {video.url}"),
    val channelToSend: String? = null,
    val notifiedVideos: List<Video>? = emptyList(),
) {
    @Serializable
    data class Video(
        val id: String,
        @Serializable(with = MongoDateSerializer::class)
        val notifiedAt: Instant? = null
    )
}

@Serializable
data class WelcomerModule(
    val isEnabled: Boolean = false,
    val joinMessage: String? = WebhookText.contentJson("{@user}, entrou no servidor!"),
    val alertWhenUserLeaves: Boolean = false,
    val sendDmWelcomeMessage: Boolean = false,
    val dmWelcomeMessage: String? = null,
    val randomJoinMessages: RandomJoinMessages? = RandomJoinMessages(),
    val leaveMessage: String? = WebhookText.contentJson("{@user}, saiu do servidor!"),
    val joinChannel: String? = null,
    val leaveChannel: String? = null,
) {
    @Serializable
    data class RandomJoinMessages(
        val isEnabled: Boolean = false,
        val messages: List<String> = emptyList()
    )
}

@Serializable
data class AntiRaidModule(
    val handleMultipleMessages: Boolean = false,
    val handleMultipleJoins: Boolean = false,
    val handleMultipleChars: Boolean = false,
    val messagesThreshold: Int = 10,
    val newUsersThreshold: Int = 5,
    val repeatedCharsThreshold: Int = 150,
    val warnsThreshold: Int = 5,
    val alertChannel: String? = null,
    val actionForMassJoin: String = "KICK",
    val actionForMassMessage: String = "WARN",
    val actionForMassChars: String = "WARN",
    val actionForMaxWarns: String = "TIMEOUT",
    val timeoutDuration: Long = 10000,
    val whitelistedChannels: List<String> = emptyList(),
    val whitelistedRoles: List<String> = emptyList(),
    val suspiciousAccountMaxAgeMs: Long = 7 * 24 * 60 * 60 * 1000L,
)

@Serializable
data class AntiNukeModule(
    var isEnabled: Boolean = false,

    // Toggles amplos (hierárquicos: o amplo implica os sub-toggles)
    var canBlockRoleNuke: Boolean = true,
    var canBlockMassBan: Boolean = true,

    // Sub-detecções (implicadas por canBlockRoleNuke)
    var blockEveryoneRoleEscalation: Boolean = true,   // @everyone ganhando permissão perigosa
    var blockDangerousRoleGrant: Boolean = true,        // membro ganhando cargo perigoso

    var massBanThreshold: Long = 3,
    var massBanTimeWindow: Long = 10_000,               // ms

    var actionForNuke: String = "NOTHING",
    var alertChannel: String? = null,
    var whitelistedUsers: MutableList<String> = mutableListOf(),
    var whitelistedRoles: MutableList<String> = mutableListOf(),
)

@Serializable
data class JoinGateModule(
    val sendDmWhenPunished: Boolean = false,
    val membersWithoutAvatarHandler: MembersWithoutAvatarHandler = MembersWithoutAvatarHandler(),
    val newAccountsHandler: NewAccountsHandler = NewAccountsHandler(),
    val unverifiedBotsAdditions: UnverifiedBotsAdditions = UnverifiedBotsAdditions(),
    val thirdPartyAuthSettings: ThirdPartyAuthSettings = ThirdPartyAuthSettings(),
    val blockMemberWithInviteLink: BlockMemberWithInviteLink = BlockMemberWithInviteLink()
) {
    @Serializable
    data class BlockMemberWithInviteLink(
        val isEnabled: Boolean = false,
        val action: String = "KICK",
        val channelToSendLogs: String = ""
    )

    @Serializable
    data class ThirdPartyAuthSettings(
        val isEnabled: Boolean = false,
        val channelToSendVerification: String = "",
        val useRobloxAuthentication: Boolean = false,
        val useSteamAuthentication: Boolean = false,
        val useRiotGamesAuthentication: Boolean = false,
        val enableSeparatedRoles: Boolean = false,
        val roleForSteam: String = "",
        val roleForRiot: String = "",
        val roleForRoblox: String = "",
        val verifiedRole: String? = ""
    )

    @Serializable
    data class UnverifiedBotsAdditions(
        val isEnabled: Boolean = false,
        val action: String = "KICK",
        val channelToSendLogs: String = "",
    )

    @Serializable
    data class NewAccountsHandler(
        val isEnabled: Boolean = false,
        val action: String = "KICK",
        val channelToSendLogs: String = "",
        val minimumAccountAge: Long = 0,
        val manualVerificationChannel: String? = null,
        val allowedRolesForVerification: List<String> = emptyList(),
    )
    @Serializable
    data class MembersWithoutAvatarHandler(
        val isEnabled: Boolean = false,
        val action: String = "KICK",
        val channelToSendLogs: String = "",
    )
}

@Serializable
data class AutoRoleModule(
    val isEnabled: Boolean = false,
    val roles: List<String> = emptyList(),
)

@Serializable
data class GuildSettings(
    val prefix: String = ".",
    val language: String = "pt-BR",
    val disabledCommands: List<String> = emptyList(),
    val blockedChannels: List<String> = emptyList(),
    val sendMessageIfChannelIsBlocked: Boolean = false,
    val deleteMessageIfCommandIsExecuted: Boolean = false,
    val usersWhoCanAccessDashboard: List<String> = emptyList(),
    val useLegacyCommands: Boolean = true
)

@Serializable
data class DashboardLog(
    val authorId: String?,
    val actionType: String?,
    val date: Long
)

// Foxyverse guilds
@Serializable
data class FoxyverseGuild(
    val serverBenefits: ServerBenefits? = null,
    val guildAdmins: List<String>? = emptyList(),
    val serverInvite: String? = null,
) {
    @Serializable
    data class ServerBenefits(
        val givePremiumIfBoosted: GivePremiumIfBoosted
    ) {
        @Serializable
        data class GivePremiumIfBoosted(
            val isEnabled: Boolean? = false,
            val notifyUser: Boolean? = false,
            val textChannelToRedeem: String? = null
        )
    }
}