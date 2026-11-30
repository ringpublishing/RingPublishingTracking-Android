/*
 * Created by Daniel Całka on 13/08/24, 1:49 PM
 * Copyright © 2024 Ringier Axel Springer Tech. All rights reserved.
 *
 */

package com.ringpublishing.tracking.com.ringpublishing.tracking.internal.factory.com.ringpublishing.tracking.internal.factory

import android.util.Base64
import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.ringpublishing.tracking.data.aureus.AureusDeboostingStrategy
import com.ringpublishing.tracking.data.aureus.AureusEventContext
import com.ringpublishing.tracking.data.aureus.AureusTeaser
import com.ringpublishing.tracking.internal.aureus.AureusEventParam
import com.ringpublishing.tracking.internal.constants.AnalyticsSystem
import com.ringpublishing.tracking.internal.factory.AureusEventFactory
import com.ringpublishing.tracking.internal.factory.EventType
import com.ringpublishing.tracking.internal.factory.EventsFactory
import com.ringpublishing.tracking.internal.factory.UserEventParam
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.slot
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import java.net.URL

class AureusEventsFactoryTest {

    private val snakeCaseGson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    private val gson = GsonBuilder().create()

    private val eventsFactory = EventsFactory(gson = gson)

    @Before
    fun `Bypass android_util_Base64 to java_util_Base64`() {
        mockkStatic(Base64::class)
        val arraySlot = slot<ByteArray>()

        every {
            Base64.encodeToString(capture(arraySlot), Base64.NO_WRAP)
        } answers {
            java.util.Base64.getEncoder().encodeToString(arraySlot.captured)
        }
    }

    @Test
    fun createNewAureusImpressionEvent_ThenCorrectResult() {
        val eventsFactory = AureusEventFactory(gson, snakeCaseGson, eventsFactory)

        val teasers = listOf(
            AureusTeaser("teaserId", "offerId", "contentId"),
            AureusTeaser("teaserId_2", "offerId_2", "contentId_2"),
        )

        val teaserWrappers = teasers.map {
            AureusEventFactory.AureusEventTeaserWrapper(it)
        }

        val aureusEventContext = AureusEventContext(
            variantUuid = "4f37f85f-a8ad-4e6c-a426-5a42fce67ecc",
            batchId = "g9fewcisss",
            recommendationId = "a5uam4ufuu",
            segmentId = "uuid_word2vec_artemis_id_bisect_50_10.8",
            impressionEventType = "AUREUS_IMPRESSION_EVENT_AND_USER_ACTION",
        )

        val event = eventsFactory.createNewAureusImpressionEvent(teasers, aureusEventContext)
        val parameters = event.parameters[AureusEventParam.EVENTS.text] as JsonArray
        val parametersObject = parameters[0].asJsonObject

        Assert.assertEquals(AnalyticsSystem.GENERIC.text, event.analyticsSystemName)
        Assert.assertEquals(EventType.AUREUS_IMPRESSION_EVENT.text, event.name)
        Assert.assertEquals(parametersObject.get(AureusEventParam.VARIANT_UUID.text).asString, aureusEventContext.variantUuid)
        Assert.assertEquals(parametersObject.get(AureusEventParam.SEGMENT_ID.text).asString, aureusEventContext.segmentId)
        Assert.assertEquals(parametersObject.get(AureusEventParam.BATCH_ID.text).asString, aureusEventContext.batchId)
        Assert.assertEquals(parametersObject.get(AureusEventParam.RECOMMENDATION_ID.text).asString, aureusEventContext.recommendationId)
        Assert.assertEquals(
            parametersObject.get(AureusEventParam.DISPLAYED_ITEMS.text).asJsonArray,
            snakeCaseGson.fromJson(snakeCaseGson.toJson(teaserWrappers), JsonArray::class.java)
        )
    }

    @Test
    fun createNewAureusImpressionEvent_segmentIdNull_segmentIdKeyOmitted() {
        val eventsFactory = AureusEventFactory(gson, snakeCaseGson, eventsFactory)

        val teasers = listOf(
            AureusTeaser("teaserId", "offerId", "contentId"),
        )

        val aureusEventContext = AureusEventContext(
            variantUuid = "4f37f85f-a8ad-4e6c-a426-5a42fce67ecc",
            batchId = "g9fewcisss",
            recommendationId = "a5uam4ufuu",
            segmentId = null,
            impressionEventType = "AUREUS_IMPRESSION_EVENT_AND_USER_ACTION",
        )

        val event = eventsFactory.createNewAureusImpressionEvent(teasers, aureusEventContext)
        val parameters = event.parameters[AureusEventParam.EVENTS.text] as JsonArray
        val parametersObject = parameters[0].asJsonObject

        Assert.assertFalse(parametersObject.has(AureusEventParam.SEGMENT_ID.text))
        Assert.assertEquals(parametersObject.get(AureusEventParam.VARIANT_UUID.text).asString, aureusEventContext.variantUuid)
    }

    private val clickEventName = "eventName"
    private val clickPublicationUrl = "https://domain.com"
    private val clickContentId = "contentId"
    private val clickContext = "selected_for_you"
    private val clickTeaser = AureusTeaser("teaserId", "offerId", clickContentId)
    private val clickAureusEventContext = AureusEventContext(
        variantUuid = "4f37f85f-a8ad-4e6c-a426-5a42fce67ecc",
        batchId = "g9fewcisss",
        recommendationId = "a5uam4ufuu",
        segmentId = "uuid_word2vec_artemis_id_bisect_50_10.8",
        impressionEventType = "AUREUS_IMPRESSION_EVENT_AND_USER_ACTION",
    )

    private fun createBaseClickEvent() = eventsFactory.createClickEvent(
        selectedEventName = clickEventName,
        publicationUrl = URL(clickPublicationUrl),
        contentIdentifier = clickContentId,
        clickContext = clickContext,
    )

    @Test
    fun appendAureusClickParameters_WithTeaserAndContext_ThenCorrectResult() {
        val aureusEventFactory = AureusEventFactory(gson, snakeCaseGson, eventsFactory)

        val event = aureusEventFactory.appendAureusClickParameters(
            event = createBaseClickEvent(),
            teaser = clickTeaser,
            eventContext = clickAureusEventContext
        )

        Assert.assertEquals(AnalyticsSystem.KROPKA_EVENTS.text, event.analyticsSystemName)
        Assert.assertEquals(EventType.CLICK.text, event.name)
        Assert.assertEquals(clickEventName, event.parameters[UserEventParam.SELECTED_ELEMENT_NAME.text])
        Assert.assertEquals(clickPublicationUrl, event.parameters[UserEventParam.TARGET_URL.text])
        Assert.assertEquals(
            clickContentId.lowercase(),
            event.parameters[UserEventParam.PAGE_VIEW_RESOURCE_IDENTIFIER.text]
        )
        Assert.assertEquals(clickContext, event.parameters[UserEventParam.CLICK_CONTEXT.text])
        Assert.assertEquals(clickTeaser.offerId, event.parameters[AureusEventParam.EI.text])
        Assert.assertEquals(prepareEncodedAureusEventContext(), event.parameters[AureusEventParam.ECX.text])
        Assert.assertNull("Passed context must not be mutated", clickAureusEventContext.teaserId)
    }

    @Test
    fun appendAureusClickParameters_WithTeaserOnly_ThenOnlyEiAdded() {
        val aureusEventFactory = AureusEventFactory(gson, snakeCaseGson, eventsFactory)

        val event = aureusEventFactory.appendAureusClickParameters(createBaseClickEvent(), clickTeaser, null)

        Assert.assertEquals(clickTeaser.offerId, event.parameters[AureusEventParam.EI.text])
        Assert.assertFalse(event.parameters.containsKey(AureusEventParam.ECX.text))
    }

    @Test
    fun appendAureusClickParameters_WithContextOnly_ThenOnlyEcxAddedWithoutTeaserId() {
        val aureusEventFactory = AureusEventFactory(gson, snakeCaseGson, eventsFactory)

        val event = aureusEventFactory.appendAureusClickParameters(
            event = createBaseClickEvent(),
            teaser = null,
            eventContext = clickAureusEventContext
        )

        Assert.assertFalse(event.parameters.containsKey(AureusEventParam.EI.text))
        Assert.assertEquals(
            prepareEncodedAureusEventContext(teaserId = null),
            event.parameters[AureusEventParam.ECX.text]
        )
    }

    @Test
    fun appendAureusClickParameters_WithoutAureusData_ThenEventUnchanged() {
        val aureusEventFactory = AureusEventFactory(gson, snakeCaseGson, eventsFactory)

        val event = aureusEventFactory.appendAureusClickParameters(createBaseClickEvent(), null, null)

        Assert.assertEquals(createBaseClickEvent().parameters, event.parameters)
    }

    @Test
    fun createDeboostingEvent_ThenCorrectResult() {
        val eventsFactory = AureusEventFactory(gson, snakeCaseGson, eventsFactory)

        val teasers = listOf(
            AureusTeaser("teaserId", "offerId", "contentId"),
            AureusTeaser("teaserId1", "offerId1", "contentId1")
        )

        val teaserWrappers = teasers.map {
            AureusEventFactory.AureusDeboostingEventTeaserWrapper(it)
        }

        val event = eventsFactory.createAureusDeboostingEvent(
            teasers = teasers,
            strategy = AureusDeboostingStrategy.CLICK,
        )

        val parameters = event.parameters[AureusEventParam.EVENTS.text] as JsonArray
        val parametersObject = parameters[0].asJsonObject

        Assert.assertEquals(event.analyticsSystemName, AnalyticsSystem.GENERIC.text)
        Assert.assertEquals(event.name, EventType.AUREUS_EVENT.text)
        Assert.assertEquals(event.parameters[AureusEventParam.VERSION.text], "1.0.1")
        Assert.assertEquals(parametersObject.get(AureusEventParam.TYPE.text).asString, "deboosting")
        Assert.assertEquals(parametersObject.get(AureusEventParam.STRATEGY.text).asString, AureusDeboostingStrategy.CLICK.text)
        Assert.assertEquals(
            parametersObject.get(AureusEventParam.ITEMS.text).asJsonArray,
            gson.fromJson(gson.toJson(teaserWrappers), JsonArray::class.java)
        )
    }

    private fun prepareEncodedAureusEventContext(teaserId: String? = "teaserId"): String? {
        // Gson skips null fields, so teaser_id is absent when there is no teaser
        val teaserIdJson = teaserId?.let { ",\"teaser_id\":\"$it\"" }.orEmpty()
        val aureusEventContextJson =
            "{\"context\":{\"aureus\":{\"variant_uuid\":\"4f37f85f-a8ad-4e6c-a426-5a42fce67ecc\",\"batch_id\"" +
                    ":\"g9fewcisss\",\"recommendation_id\":\"a5uam4ufuu\",\"segment_id\":\"uuid_word2vec_artemis_id_bisect_50_10.8\"$teaserIdJson}}}"
        return runCatching {
            Base64.encodeToString(aureusEventContextJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        }.getOrNull()
    }
}
