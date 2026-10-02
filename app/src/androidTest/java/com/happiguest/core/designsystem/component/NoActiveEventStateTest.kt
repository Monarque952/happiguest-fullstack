package com.happiguest.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.happiguest.core.designsystem.theme.HappiGuestTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NoActiveEventStateTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun stateOccupiesTheAvailableContentHeight() {
        composeRule.setContent {
            HappiGuestTheme {
                Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
                    NoActiveEventState(onOpenSettings = {})
                }
            }
        }

        val rootHeight = composeRule.onRoot().fetchSemanticsNode().boundsInRoot.height
        val stateHeight = composeRule
            .onNodeWithTag("no_active_event_state")
            .fetchSemanticsNode()
            .boundsInRoot
            .height

        assertEquals(rootHeight, stateHeight, 0.5f)
    }

    @Test
    fun stateUsesBreathableSpacingBetweenMessageElements() {
        composeRule.setContent {
            HappiGuestTheme {
                Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
                    NoActiveEventState(onOpenSettings = {})
                }
            }
        }

        val icon = composeRule
            .onNodeWithContentDescription("Aucun événement sélectionné")
            .fetchSemanticsNode()
            .boundsInRoot
        val title = composeRule
            .onNodeWithText("Sélectionnez un événement pour commencer")
            .fetchSemanticsNode()
            .boundsInRoot
        val description = composeRule
            .onNodeWithText("Les invitations, entrées et statistiques seront affichées pour l’événement choisi.")
            .fetchSemanticsNode()
            .boundsInRoot
        val button = composeRule
            .onNodeWithTag("open_event_settings_button")
            .fetchSemanticsNode()
            .boundsInRoot

        with(composeRule.density) {
            assertEquals(20.dp.toPx(), title.top - icon.bottom, 0.5f)
            assertEquals(12.dp.toPx(), description.top - title.bottom, 0.5f)
            assertEquals(28.dp.toPx(), button.top - description.bottom, 0.5f)
        }
    }
}
