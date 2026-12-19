package com.victorious.akbaracademy.alerts

import org.junit.Assert.assertEquals
import org.junit.Test

class AdhanChannelPolicyTest {
    private val stock = AdhanChannelPolicy.Channel(
        expectedSound = true,
        stockImportance = true,
        stockVibration = true,
        userSetSound = false,
        userSetImportance = false,
        bypassesDnd = false,
    )
    private val ready = AdhanChannelPolicy.State(
        explicitVerifiedSelection = true,
        notificationsAllowed = true,
        systemNotificationsAudible = true,
        source = stock,
        target = null,
    )

    @Test fun onlyAnEligibleSelectionMayCreateOrReuseAChannel() {
        assertEquals(AdhanChannelPolicy.Decision.CREATE_TARGET, AdhanChannelPolicy.decide(ready))
        assertEquals(
            AdhanChannelPolicy.Decision.USE_TARGET,
            AdhanChannelPolicy.decide(ready.copy(target = stock)),
        )
    }

    @Test fun absentOrUnsuitableSourceDoesNotSwitchChannels() {
        listOf(
            null, stock.copy(expectedSound = false), stock.copy(stockImportance = false),
            stock.copy(stockVibration = false), stock.copy(userSetSound = true),
            stock.copy(userSetImportance = true), stock.copy(bypassesDnd = true),
            stock.copy(userSetSound = null), stock.copy(userSetImportance = null),
        ).forEach { source ->
            assertEquals(AdhanChannelPolicy.Decision.KEEP_SOURCE, AdhanChannelPolicy.decide(ready.copy(source = source)))
        }
    }

    @Test fun changedTargetDoesNotRecreateChannelOrFallBackToAnAudibleSound() {
        listOf(
            stock.copy(expectedSound = false), stock.copy(stockImportance = false),
            stock.copy(stockVibration = false), stock.copy(userSetSound = true),
            stock.copy(userSetImportance = true), stock.copy(bypassesDnd = true),
            stock.copy(userSetSound = null), stock.copy(userSetImportance = null),
        ).forEach { target ->
            assertEquals(
                AdhanChannelPolicy.Decision.SUPPRESS,
                AdhanChannelPolicy.decide(ready.copy(target = target)),
            )
        }
    }

    @Test fun unavailableOrMutedSystemNeverSwitchesChannels() {
        listOf(
            ready.copy(explicitVerifiedSelection = false),
            ready.copy(notificationsAllowed = false),
            ready.copy(systemNotificationsAudible = false),
        ).forEach { state ->
            assertEquals(AdhanChannelPolicy.Decision.KEEP_SOURCE, AdhanChannelPolicy.decide(state))
        }
    }
}
