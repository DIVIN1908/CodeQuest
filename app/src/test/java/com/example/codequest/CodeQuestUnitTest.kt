package com.example.codequest

import com.example.codequest.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class CodeQuestUnitTest {

    @Test
    fun testLanguageTrackEnumCompleteness() {
        assertEquals(8, LanguageTrack.entries.size)
        val python = LanguageTrack.PYTHON
        assertEquals("Python", python.displayName)
        assertEquals("python", python.id)
    }

    @Test
    fun testGameModeTypes() {
        assertEquals(7, GameModeType.entries.size)
        assertTrue(GameModeType.entries.any { it.id == "predict_output" })
        assertTrue(GameModeType.entries.any { it.id == "debugging" })
        assertTrue(GameModeType.entries.any { it.id == "code_puzzle" })
        assertTrue(GameModeType.entries.any { it.id == "fill_missing" })
        assertTrue(GameModeType.entries.any { it.id == "find_bug" })
        assertTrue(GameModeType.entries.any { it.id == "concept_battle" })
        assertTrue(GameModeType.entries.any { it.id == "daily_mission" })
    }

    @Test
    fun testDifficultyMultiplier() {
        assertEquals(1.0f, DifficultyLevel.BEGINNER.multiplier, 0.01f)
        assertEquals(1.5f, DifficultyLevel.INTERMEDIATE.multiplier, 0.01f)
        assertEquals(2.0f, DifficultyLevel.ADVANCED.multiplier, 0.01f)
    }

    @Test
    fun testUserProfileDefaults() {
        val user = UserProfile()
        assertEquals("Code Adventurer", user.displayName)
        assertEquals(3, user.level)
        assertEquals(240, user.totalXp)
        assertEquals(150, user.coins)
    }

    @Test
    fun testSandboxExecutionUnconfigured() {
        val unconfigured = CodeExecutionResult(
            stdout = "Sandboxed Compiler API is unconfigured.",
            stderr = "",
            exitCode = 0,
            executionTimeMs = 0,
            isSuccess = false,
            isSandboxConfigured = false
        )
        assertFalse(unconfigured.isSandboxConfigured)
        assertFalse(unconfigured.isSuccess)
    }
}
