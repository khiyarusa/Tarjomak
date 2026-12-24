package com.tarjomak.app.privacy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityPolicyTest {
    @Test
    fun offlineManifestRejectsNetworkAndAdPermissions() {
        assertTrue(SecurityPolicy.isOfflineManifestClean(listOf("android.permission.POST_NOTIFICATIONS")))
        assertFalse(SecurityPolicy.isOfflineManifestClean(listOf("android.permission.INTERNET")))
        assertFalse(SecurityPolicy.isOfflineManifestClean(listOf("android.permission.ACCESS_NETWORK_STATE")))
        assertFalse(SecurityPolicy.isOfflineManifestClean(listOf("com.google.android.gms.permission.AD_ID")))
    }

    @Test
    fun packPathsAndLicensesAreValidated() {
        assertTrue(SecurityPolicy.isSafeRelativePath("model.bin"))
        assertTrue(SecurityPolicy.isSafeRelativePath("nested/vocab.spm"))
        assertFalse(SecurityPolicy.isSafeRelativePath("../escape"))
        assertFalse(SecurityPolicy.isSafeRelativePath("/absolute"))
        assertTrue(SecurityPolicy.containsNonCommercialLicense(listOf("CC-BY-NC-4.0")))
        assertFalse(SecurityPolicy.containsNonCommercialLicense(listOf("MPL-2.0", "Apache-2.0")))
    }
}
