package com.tarjomak.app.ui

import com.tarjomak.app.data.GlossaryStore
import com.tarjomak.app.data.GlossaryMutationResult
import com.tarjomak.app.data.HistoryStore
import com.tarjomak.app.importer.BoundsDecision
import com.tarjomak.app.importer.ImageBoundsPolicy
import com.tarjomak.app.ui.accessibility.TalkBackFlow
import com.tarjomak.app.ui.accessibility.TalkBackStage
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Consolidated critical user-flow regression checks (pure JVM, run in Android CI). */
class VerificationFlowsTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun onboardingThenManualImageTranslationAndCopy() {
        val flow = FirstSuccessFlow()
        flow.skipOnboarding()
        flow.chooseImage()
        flow.onOcrReady()
        flow.onTranslated()
        flow.showResult()
        flow.copyResult()
        flow.finish()
        assertEquals(FirstSuccessStep.DONE, flow.step)
        val bounds = ImageBoundsPolicy.evaluate(1440, 3200)
        assertTrue(bounds is BoundsDecision.Allowed)
        assertEquals(2, (bounds as BoundsDecision.Allowed).sampleSize)
    }

    @Test
    fun historyAndGlossaryCrudUndoExportFlows() {
        val historyFile = File(temp.root, "history.json")
        val history = HistoryStore(historyFile)
        val item = history.add("Hello", "سلام", "EN_FA")
        assertNotNull(item)
        history.toggleFavorite(item!!.id)
        val snapshot = history.all().single()
        history.delete(item.id)
        assertEquals(0, history.all().size)
        history.restore(snapshot)
        assertTrue(history.search("hello").single().favorite)
        val exported = history.exportJson()
        val imported = HistoryStore(File(temp.root, "history-import.json"))
        assertEquals(1, imported.importJson(exported))
        assertEquals(1, imported.all().size)

        val glossary = GlossaryStore(File(temp.root, "glossary.json"))
        assertTrue(glossary.add("brand", "برند") is GlossaryMutationResult.Added)
        assertTrue(glossary.add("brand", "نام") is GlossaryMutationResult.Conflict)
        assertTrue(glossary.update(glossary.all().single().id, "brand", "نشان", "any", false) is GlossaryMutationResult.Added)
        assertEquals("نشان", glossary.search("brand").single().target)
        assertTrue(SettingsSearch.matches("help", "Help and guides", "Search help"))
    }

    @Test
    fun suggestionTalkBackFlowCopyShareRetranslate() {
        val talkBack = TalkBackFlow()
        talkBack.translate()
        talkBack.showResult()
        talkBack.retranslate()
        talkBack.share("سلام")
        talkBack.copy("سلام")
        assertEquals(TalkBackStage.COPIED, talkBack.stage)
        assertEquals("سلام", talkBack.copiedText)
        assertEquals(1, talkBack.retranslatedCount)
    }
}
