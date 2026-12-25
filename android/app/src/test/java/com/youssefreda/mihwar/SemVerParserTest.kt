/*
 * Mihwar (مِحْوَر) — Personal Rhythm, Daily Focus & Goals Engine
 * Copyright (c) 2026 Eng. Youssef Reda. All Rights Reserved.
 */

package com.youssefreda.mihwar

import com.youssefreda.mihwar.update.SemVerParser
import com.youssefreda.mihwar.update.UpdateChecker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerParserTest {

    @Test
    fun comparesSemanticVersionsProperly() {
        assertTrue(SemVerParser.isNewer("v1.1.0", "1.0.0"))
        assertTrue(SemVerParser.isNewer("2.0.0", "1.9.9"))
        assertTrue(SemVerParser.isNewer("v1.0.1", "1.0.0"))
        assertFalse(SemVerParser.isNewer("1.0.0", "1.0.0"))
        assertFalse(SemVerParser.isNewer("v0.9.5", "1.0.0"))
    }

    @Test
    fun validatesDownloadUrlAllowlist() {
        assertTrue(
            UpdateChecker.isAllowedDownloadUrl(
                "https://github.com/YoussefRIsmail/mihwar-releases/releases/download/v1.0.1/app-release.apk"
            )
        )
        assertTrue(
            UpdateChecker.isAllowedDownloadUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/12345"
            )
        )
        assertFalse(
            UpdateChecker.isAllowedDownloadUrl("http://github.com/YoussefRIsmail/mihwar-releases/app.apk")
        )
        assertFalse(
            UpdateChecker.isAllowedDownloadUrl("https://evil.example.com/app.apk")
        )
    }
}
