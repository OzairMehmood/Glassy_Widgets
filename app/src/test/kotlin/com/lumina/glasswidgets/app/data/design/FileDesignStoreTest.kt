package com.lumina.glasswidgets.app.data.design

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileDesignStoreTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun TestScopeStore(scope: kotlinx.coroutines.test.TestScope) =
        FileDesignStore(tmp.root, StandardTestDispatcher(scope.testScheduler))

    private fun design(id: String, t: Long = 1L): WidgetDesign =
        DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, t, id)

    @Test fun codecRoundTripKeepsEveryField() {
        val d = design("x").copy(sourceTemplateId = "tpl", name = "Café = ünï\nline")
        assertEquals(d, DesignCodec.decode(DesignCodec.encode(d)))
    }

    @Test fun codecRejectsGarbageAndNewerSchema() {
        assertNull(DesignCodec.decode("not a design"))
        assertNull(DesignCodec.decode(DesignCodec.encode(design("x")).replace("schema=1", "schema=99")))
    }

    @Test fun saveThenReloadInNewInstance() = runTest {
        TestScopeStore(this).save(design("a")).getOrThrow()
        val reopened = TestScopeStore(this)
        assertEquals("a", reopened.get("a")?.id)
        assertEquals(listOf("a"), reopened.designs.first().map { it.id })
    }

    @Test fun invalidDesignFailsAndIsNotWritten() = runTest {
        val s = TestScopeStore(this)
        val r = s.save(design("a").copy(name = ""))
        assertTrue(r.isFailure)
        assertNull(s.get("a"))
    }

    @Test fun unsafeIdIsRefused() = runTest {
        assertTrue(TestScopeStore(this).save(design("../evil")).isFailure)
    }

    @Test fun draftSurvivesRestartAndSaveClearsIt() = runTest {
        val s = TestScopeStore(this)
        s.saveDraft(design("a")).getOrThrow()
        assertNotNull(TestScopeStore(this).getDraft("a"))
        s.save(design("a")).getOrThrow()
        assertNull(s.getDraft("a"))
    }

    @Test fun corruptFileIsSkipped() = runTest {
        val s = TestScopeStore(this)
        s.save(design("a")).getOrThrow()
        java.io.File(tmp.root, "designs/bad.properties").writeText("garbage")
        assertEquals(listOf("a"), TestScopeStore(this).designs.first().map { it.id })
    }

    @Test fun bindingsAreIndependentAndDeleteUnbinds() = runTest {
        val s = TestScopeStore(this)
        s.save(design("a")); s.save(design("b"))
        s.bind(1, "a"); s.bind(2, "a"); s.bind(3, "b")
        assertEquals(listOf(1, 2), s.widgetIdsFor("a"))
        s.delete("a")
        assertNull(s.designIdFor(1))
        assertEquals("b", TestScopeStore(this).designIdFor(3))
        assertEquals(mapOf(3 to "b"), s.bindings.first())
    }

    @Test fun remapMovesBinding() = runTest {
        val s = TestScopeStore(this)
        s.bind(1, "a"); s.remap(1, 9)
        assertNull(s.designIdFor(1)); assertEquals("a", s.designIdFor(9))
    }

    @Test fun pendingIsClaimedOnceAndExpires() = runTest {
        val s = TestScopeStore(this)
        assertTrue(s.setPending("a", 0L))
        assertFalse(s.setPending("b", 1_000L))
        assertEquals("a", s.claimPending(2_000L))
        assertNull(s.claimPending(2_001L))
        s.setPending("a", 0L)
        assertNull(s.claimPending(61_000L))
    }
}
