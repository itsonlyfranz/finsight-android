package com.example.finsightai.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.finsightai.model.GoalProjection
import com.example.finsightai.model.SavingsGoal
import com.example.finsightai.theme.FinSightAITheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The goal card's banner and milestone sentence are stacked, and AI text carries a plain attribution. */
@RunWith(AndroidJUnit4::class)
class GoalAndAttributionLayoutTest {
    @get:Rule val rule = createComposeRule()

    private val banner = "Reached in 11 months at +₱182/mo - Funded by November 2027!"
    private val milestone = "Your next milestone is reaching ₱182.35 saved toward your ₱45,000.00 emergency fund, " +
        "which keeps the completion in November 2027 on track if the monthly cutbacks continue."

    private fun projection(aiContext: String?) = GoalProjection(
        goal = SavingsGoal("g1", "Emergency fund", 45_000.0, 0.0, "🛟", "Six months of expenses"),
        remainingAmount = 45_000.0,
        progressPercentage = 0f,
        monthsToReach = 11,
        formattedTargetDate = "November 2027",
        badgeText = banner,
        aiContext = aiContext,
    )

    @Test fun goalBannerAndMilestoneSentenceAreBothShownAndNeverOverlap() {
        rule.setContent {
            FinSightAITheme { Column(Modifier.width(360.dp)) { SavingsGoalCountdownItem(projection(milestone), onEdit = {}) } }
        }
        rule.onNodeWithText(banner).assertIsDisplayed()
        rule.onNodeWithTag("goal_ai_context_g1").assertIsDisplayed().assertTextEquals(milestone)
        val bannerBounds = rule.onNodeWithText(banner).getUnclippedBoundsInRoot()
        val contextBounds = rule.onNodeWithTag("goal_ai_context_g1").getUnclippedBoundsInRoot()
        assertTrue(
            "the milestone sentence starts below the banner (banner=$bannerBounds, sentence=$contextBounds)",
            contextBounds.top >= bannerBounds.bottom,
        )
    }

    @Test fun goalWithoutMilestoneSentenceShowsOnlyTheBanner() {
        rule.setContent {
            FinSightAITheme { Column(Modifier.width(360.dp)) { SavingsGoalCountdownItem(projection(null), onEdit = {}) } }
        }
        rule.onNodeWithText(banner).assertIsDisplayed()
        assertEquals(0, rule.onAllNodes(hasTestTag("goal_ai_context_g1")).fetchSemanticsNodes().size)
    }

    @Test fun milestoneCardAttributionIsPlainCodexWithNoEmailOrModelId() {
        rule.setContent {
            FinSightAITheme {
                AiContextCard(aiExplanation = "Cutbacks free up ₱182 a month.", generatedBy = "Codex (codex-auto-review) · someone@example.com")
            }
        }
        rule.onNodeWithTag("sim_generated_by").assertIsDisplayed().assertTextEquals("✨ Written by Codex")
    }
}
