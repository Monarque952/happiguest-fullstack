package com.happiguest.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithTag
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

        val verticalPadding = with(composeRule.density) { 72.dp.toPx() }
        assertEquals(rootHeight, stateHeight + verticalPadding, 0.5f)
    }
}
