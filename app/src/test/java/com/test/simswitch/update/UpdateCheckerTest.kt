package com.test.simswitch.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {
    @Test fun newerVersion() = assertTrue(UpdateChecker.compareVersions("3.8.0", "3.7.0") > 0)
    @Test fun sameVersion() = assertEquals(0, UpdateChecker.compareVersions("v3.7.0", "3.7"))
    @Test fun olderVersion() = assertTrue(UpdateChecker.compareVersions("3.6.9", "3.7.0") < 0)
    @Test fun numericNotLexical() = assertTrue(UpdateChecker.compareVersions("3.10.0", "3.9.0") > 0)
}
