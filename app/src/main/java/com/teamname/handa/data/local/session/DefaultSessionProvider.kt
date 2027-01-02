package com.teamname.handa.data.local.session

import com.teamname.handa.data.local.SeedData
import com.teamname.handa.domain.repository.SessionProvider
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Development fallback for owner/barangay ids.
 * TODO(Member 2 / Week 9-10 handoff): read FirebaseAuth.currentUser?.uid and the session
 * DataStore here once the auth module is restored on main.
 */
@Singleton
class DefaultSessionProvider @Inject constructor() : SessionProvider {
    override suspend fun currentUserId(): String = LOCAL_USER_ID

    override suspend fun currentBarangayId(): String = SeedData.DEFAULT_BARANGAY

    private companion object {
        const val LOCAL_USER_ID = "local_user"
    }
}
