/*
 *  Created by Grzegorz Małopolski on 9/21/21, 3:30 PM
 * Copyright © 2021 Ringier Axel Springer Tech. All rights reserved.
 *
 */
package com.ringpublishing.tracking

import com.ringpublishing.tracking.data.aureus.AureusDeboostingStrategy
import com.ringpublishing.tracking.data.aureus.AureusEventContext
import com.ringpublishing.tracking.data.aureus.AureusTeaser
import com.ringpublishing.tracking.internal.aureus.ImpressionEventType
import com.ringpublishing.tracking.internal.log.Logger

/**
 * Aureus events
 *
 * Reports 'Aureus' impression event
 *
 * @param teasers list of AureusTeaser instances
 * @param eventContext AureusContext instance
 */
@Suppress("unused")
fun RingPublishingTracking.reportAureusImpression(
    teasers: List<AureusTeaser>,
    eventContext: AureusEventContext
) {
    Logger.debug("Reporting 'Aureus' offers impression event for teasers: $teasers")
    when (eventContext.impressionEventType.uppercase()) {
        ImpressionEventType.USER_ACTION.name -> {
            reportEvent(
                event = aureusEventFactory.createLegacyAureusImpressionEvent(teasers)
            )
        }

        ImpressionEventType.AUREUS_IMPRESSION_EVENT_AND_USER_ACTION.name -> {
            reportEvent(
                event = aureusEventFactory.createLegacyAureusImpressionEvent(teasers)
            )
            reportEvent(
                event = aureusEventFactory.createNewAureusImpressionEvent(teasers, eventContext)
            )
        }

        else -> reportEvent(
            event = aureusEventFactory.createNewAureusImpressionEvent(teasers, eventContext)
        )
    }
}

/**
 * Reports 'Aureus' deboosting event
 *
 * @param strategy deboosting strategy
 * @param teasers list of AureusTeaser instances
 */
fun RingPublishingTracking.reportAureusDeboostingEvent(
    strategy: AureusDeboostingStrategy,
    teasers: List<AureusTeaser>,
) {
    val deboostingEvent = aureusEventFactory.createAureusDeboostingEvent(
        strategy = strategy,
        teasers = teasers
    )
    reportEvent(deboostingEvent)
}
