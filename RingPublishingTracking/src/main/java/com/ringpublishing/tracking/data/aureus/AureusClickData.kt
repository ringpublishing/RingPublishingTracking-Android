package com.ringpublishing.tracking.data.aureus

/**
 * AureusClickData
 *
 * Aureus data attached to a content click of an Aureus recommendation.
 * Teaser and event context always go together, so a click carries either both or no Aureus data.
 *
 * @param teaser: Aureus teaser which was clicked
 * @param eventContext: Aureus event context of the recommendation
 */
data class AureusClickData(
    val teaser: AureusTeaser,
    val eventContext: AureusEventContext
)
