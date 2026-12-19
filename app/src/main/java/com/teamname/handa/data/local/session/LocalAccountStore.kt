package com.teamname.handa.data.local.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.teamname.handa.di.AccountDataStore
import com.teamname.handa.domain.model.UserRole
import kotlinx.coroutines.flow.first
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/** A local account as the rest of the app sees it. The password is never part of it. */
data class LocalAccount(
    val uid: String,
    val email: String,
    val displayName: String,
    val barangayId: String,
    val role: UserRole = UserRole.RESIDENT
)

/**
 * Accounts for development builds that have no Firebase project (no google-services.json).
 * Real builds use Firebase Auth and never touch this class.
 *
 *  - Kept in its own DataStore, so logging out (which wipes the session store) cannot delete accounts.
 *  - One record per email. The key is the SHA-256 of the lower-cased email, so `A@x.com` and `a@x.com`
 *    are the same account and different emails can never collide.
 *  - Passwords are stored only as a salted PBKDF2 hash (never the password itself), and the whole
 *    record is additionally AES-GCM encrypted with the Keystore key.
 */
@Singleton
class LocalAccountStore @Inject constructor(
    @AccountDataStore private val dataStore: DataStore<Preferences>,
    private val crypto: CryptoManager
) {
    private class Record(
        val account: LocalAccount,
        val passwordHash: String,
        val salt: String
    )

    suspend fun exists(email: String): Boolean = read(dataStore.data.first(), email) != null

    suspend fun getAccount(email: String): LocalAccount? = read(dataStore.data.first(), email)?.account

    /** @return the new account, or null if that email is already registered. */
    suspend fun create(email: String, displayName: String, password: String, barangayId: String): LocalAccount? {
        val normalized = normalize(email)
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val record = Record(
            account = LocalAccount(
                uid = "local_" + sha256Hex(normalized).take(UID_HASH_CHARS),
                email = email.trim(),
                displayName = displayName,
                barangayId = barangayId
            ),
            passwordHash = encode(hash(password, salt)),
            salt = encode(salt)
        )
        var created = false
        dataStore.edit { prefs ->
            // Checked inside the same transaction, so two quick taps can't register the email twice.
            if (read(prefs, email) == null) {
                prefs[keyFor(normalized)] = crypto.encrypt(serialize(record))
                created = true
            }
        }
        return if (created) record.account else null
    }

    /** @return the account if [password] is correct (case-sensitive), otherwise null. */
    suspend fun verify(email: String, password: String): LocalAccount? {
        val record = read(dataStore.data.first(), email) ?: return null
        val expected = decode(record.passwordHash)
        val actual = hash(password, decode(record.salt))
        return if (MessageDigest.isEqual(expected, actual)) record.account else null
    }

    suspend fun updateBarangay(email: String, barangayId: String) {
        dataStore.edit { prefs ->
            val record = read(prefs, email) ?: return@edit
            val updated = Record(record.account.copy(barangayId = barangayId), record.passwordHash, record.salt)
            prefs[keyFor(normalize(email))] = crypto.encrypt(serialize(updated))
        }
    }

    private fun read(prefs: Preferences, email: String): Record? {
        val encrypted = prefs[keyFor(normalize(email))] ?: return null
        // Unreadable (e.g. the Keystore key was lost) counts as "no account", so it can be re-created.
        val plain = crypto.decrypt(encrypted) ?: return null
        return parse(plain)
    }

    // displayName goes last so it may contain anything, including line breaks.
    private fun serialize(r: Record): String = listOf(
        r.account.uid, r.account.email, r.passwordHash, r.salt,
        r.account.barangayId, r.account.role.raw, r.account.displayName
    ).joinToString("\n")

    private fun parse(plain: String): Record? {
        val p = plain.split("\n", limit = FIELD_COUNT)
        if (p.size < FIELD_COUNT) return null
        return Record(
            account = LocalAccount(
                uid = p[0], email = p[1], displayName = p[6],
                barangayId = p[4], role = UserRole.fromRaw(p[5])
            ),
            passwordHash = p[2],
            salt = p[3]
        )
    }

    private fun normalize(email: String) = email.trim().lowercase()

    private fun keyFor(normalizedEmail: String): Preferences.Key<String> =
        stringPreferencesKey("loc_acc_" + sha256Hex(normalizedEmail))

    private fun hash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun sha256Hex(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
    private fun decode(text: String): ByteArray = Base64.getDecoder().decode(text)

    private companion object {
        const val FIELD_COUNT = 7
        const val SALT_BYTES = 16
        const val UID_HASH_CHARS = 24
        const val PBKDF2_ITERATIONS = 100_000
        const val HASH_BITS = 256
    }
}
