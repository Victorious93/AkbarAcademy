package com.victorious.akbaracademy.alerts

/** Pure admission policy; does not post, create channels or alter user settings. */
internal object AdhanChannelPolicy {
    data class Channel(
        val expectedSound: Boolean,
        val stockImportance: Boolean,
        val stockVibration: Boolean,
        val userSetSound: Boolean?,
        val userSetImportance: Boolean?,
        val bypassesDnd: Boolean,
    ) {
        fun matchesUnmodifiedSettings() =
            expectedSound && stockImportance && stockVibration &&
                userSetSound == false && userSetImportance == false && !bypassesDnd
    }

    data class State(
        val explicitVerifiedSelection: Boolean,
        val notificationsAllowed: Boolean,
        val systemNotificationsAudible: Boolean,
        val source: Channel?,
        val target: Channel?,
    )

    enum class Decision {
        KEEP_SOURCE, CREATE_TARGET, USE_TARGET,
        /** Don't replace an altered target or fall back to an audible channel. */
        SUPPRESS,
    }

    fun decide(state: State): Decision {
        if (!state.explicitVerifiedSelection || !state.notificationsAllowed ||
            !state.systemNotificationsAudible || state.source?.matchesUnmodifiedSettings() != true
        ) return Decision.KEEP_SOURCE

        val target = state.target ?: return Decision.CREATE_TARGET
        return if (target.matchesUnmodifiedSettings()) Decision.USE_TARGET else Decision.SUPPRESS
    }
}
