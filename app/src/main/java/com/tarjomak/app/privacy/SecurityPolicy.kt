package com.tarjomak.app.privacy

/** Offline-flavor security invariants enforced in tests and release audits. */
object SecurityPolicy {
    val forbiddenPermissions: Set<String> = setOf(
        "android.permission.INTERNET",
        "android.permission.ACCESS_NETWORK_STATE",
        "android.permission.ACCESS_WIFI_STATE",
        "com.google.android.gms.permission.AD_ID",
    )

    fun isOfflineManifestClean(permissionNames: List<String>): Boolean =
        permissionNames.none { it in forbiddenPermissions }

    fun isSafeRelativePath(path: String): Boolean {
        if (path.isEmpty() || path.startsWith("/") || path.contains('\\')) return false
        return path.split('/').all { it.isNotEmpty() && it != "." && it != ".." }
    }

    fun containsNonCommercialLicense(licenses: List<String>): Boolean =
        licenses.any { license ->
            val upper = license.uppercase()
            upper.contains("NONCOMMERCIAL") || upper.contains("NON-COMMERCIAL") || upper.contains("NC")
        }
}
