package com.teamname.handa

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.teamname.handa.data.local.session.CryptoManager
import com.teamname.handa.data.local.session.LocalAccountStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAccountStoreTest {

    private val fakeCrypto = object : CryptoManager() {
        override fun encrypt(plainText: String): String = "enc_$plainText"
        override fun decrypt(encoded: String): String? =
            if (encoded.startsWith("enc_")) encoded.substring(4) else null
    }

    private val dataStore = FakeDataStore()
    private val store = LocalAccountStore(dataStore, fakeCrypto)

    @Test
    fun `created account can be found regardless of email case`() = runTest {
        store.create("User@Test.com", "User Test", "SecretPassword123", "san_isidro")

        assertTrue(store.exists("user@test.com"))
        assertTrue(store.exists("  USER@TEST.COM "))
        assertEquals("san_isidro", store.getAccount("USER@test.com")?.barangayId)
    }

    @Test
    fun `same email cannot be registered twice`() = runTest {
        assertNotNull(store.create("a@b.com", "First", "password1", "x"))
        assertNull(store.create("A@B.com", "Second", "password2", "y"))

        // The first account is untouched.
        assertEquals("First", store.getAccount("a@b.com")?.displayName)
        assertNotNull(store.verify("a@b.com", "password1"))
        assertNull(store.verify("a@b.com", "password2"))
    }

    @Test
    fun `different emails get different ids`() = runTest {
        val a = store.create("a@b.com", "A", "password1", "")!!
        val b = store.create("b@b.com", "B", "password1", "")!!
        assertNotEquals(a.uid, b.uid)
    }

    @Test
    fun `password check is exact and case sensitive`() = runTest {
        store.create("a@b.com", "A", "SecretPassword123", "")

        assertNotNull(store.verify("a@b.com", "SecretPassword123"))
        assertNull(store.verify("a@b.com", "secretpassword123"))
        assertNull(store.verify("a@b.com", "wrong"))
        assertNull(store.verify("nobody@b.com", "SecretPassword123"))
    }

    @Test
    fun `password is never stored in readable form`() = runTest {
        store.create("a@b.com", "A", "SecretPassword123", "")

        val stored = dataStore.snapshot().asMap().values.joinToString()
        assertFalse(stored.contains("SecretPassword123"))
    }

    @Test
    fun `account and barangay survive a new store instance`() = runTest {
        store.create("a@b.com", "A", "password1", "")
        store.updateBarangay("a@b.com", "san_isidro")

        // Simulates the app being closed and reopened: same storage, fresh object.
        val reopened = LocalAccountStore(dataStore, fakeCrypto)
        assertEquals("san_isidro", reopened.verify("a@b.com", "password1")?.barangayId)
    }

    @Test
    fun `display name may contain line breaks`() = runTest {
        store.create("a@b.com", "Line1\nLine2", "password1", "b")
        assertEquals("Line1\nLine2", store.getAccount("a@b.com")?.displayName)
    }
}

private class FakeDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())

    override val data: Flow<Preferences> get() = state

    fun snapshot(): Preferences = state.value

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}
