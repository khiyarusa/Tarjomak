package com.tarjomak.app.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaPermissionPolicyTest {
    @Test
    fun evaluatesLegacyAndModernApis() {
        assertEquals(MediaAccessLevel.FULL, MediaPermissionPolicy.evaluate(32, false, true, false))
        assertEquals(MediaAccessLevel.DENIED, MediaPermissionPolicy.evaluate(32, false, false, false))
        assertEquals(MediaAccessLevel.FULL, MediaPermissionPolicy.evaluate(33, true, false, false))
        assertEquals(MediaAccessLevel.DENIED, MediaPermissionPolicy.evaluate(33, false, false, false))
    }

    @Test
    fun detectsAndroid14PartialPhotoAccess() {
        assertEquals(MediaAccessLevel.PARTIAL, MediaPermissionPolicy.evaluate(34, false, false, true))
        assertEquals(MediaAccessLevel.DENIED, MediaPermissionPolicy.evaluate(34, false, false, false))
        // Partial flag does not apply before Android 14.
        assertEquals(MediaAccessLevel.DENIED, MediaPermissionPolicy.evaluate(33, false, false, true))
    }

    @Test
    fun permissionRequestsAreMinimalPerApi() {
        assertEquals(listOf("android.permission.READ_EXTERNAL_STORAGE"), MediaPermissionPolicy.permissionsToRequest(32))
        assertEquals(
            listOf(
                "android.permission.READ_MEDIA_IMAGES",
                "android.permission.POST_NOTIFICATIONS",
            ),
            MediaPermissionPolicy.permissionsToRequest(33),
        )
        val modern = MediaPermissionPolicy.permissionsToRequest(34)
        assertTrue(modern.contains("android.permission.READ_MEDIA_VISUAL_USER_SELECTED"))
        assertTrue(modern.contains("android.permission.READ_MEDIA_IMAGES"))
        assertTrue(modern.contains("android.permission.POST_NOTIFICATIONS"))
    }
}
