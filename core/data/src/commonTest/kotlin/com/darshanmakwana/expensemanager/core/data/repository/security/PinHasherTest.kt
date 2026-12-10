package com.darshanmakwana.expensemanager.core.data.repository.security

import com.darshanmakwana.expensemanager.core.data.repository.backup.prepareCryptoForTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class PinHasherTest {

    @BeforeTest
    fun prepare() = prepareCryptoForTest()

    @Test
    fun hashesAndVerifiesValidFourDigitPin() = runTest {
        val stored = PinHasher.hash("1234")

        assertTrue(PinHasher.verify("1234", stored))
        assertFalse(PinHasher.verify("0000", stored))
        assertFalse(PinHasher.verify("123", stored))
        assertFalse(PinHasher.verify("12345", stored))
        assertFalse(PinHasher.verify("abcd", stored))
    }

    @Test
    fun usesUniqueSaltPerHash() = runTest {
        val first = PinHasher.hash("4829")
        val second = PinHasher.hash("4829")

        assertNotEquals(first, second)
        assertTrue(PinHasher.verify("4829", first))
        assertTrue(PinHasher.verify("4829", second))
    }

    @Test
    fun rejectsMalformedStoredHash() = runTest {
        assertFalse(PinHasher.verify("1234", "invalid"))
        assertFalse(PinHasher.verify("1234", "abcd:ef01"))
    }
}
