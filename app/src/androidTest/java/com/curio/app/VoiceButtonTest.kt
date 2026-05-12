package com.curio.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.curio.app.ui.kids.VoiceButton
import com.curio.app.ui.theme.CurioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VoiceButtonTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun voiceButton_isDisplayed() {
        composeTestRule.setContent {
            CurioTheme {
                VoiceButton(onTap = {})
            }
        }
        composeTestRule
            .onNodeWithContentDescription("Tap to speak your question", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun voiceButton_tapInvokesCallback() {
        var tapped = false
        composeTestRule.setContent {
            CurioTheme {
                VoiceButton(onTap = { tapped = true })
            }
        }
        composeTestRule
            .onNodeWithContentDescription("Tap to speak your question", substring = true)
            .performClick()
        assertTrue("onTap callback was not invoked", tapped)
    }

    @Test
    fun voiceButton_listeningState_isDisplayed() {
        composeTestRule.setContent {
            CurioTheme {
                VoiceButton(onTap = {}, isListening = true)
            }
        }
        composeTestRule
            .onNodeWithContentDescription("Tap to speak your question", substring = true)
            .assertIsDisplayed()
    }
}
