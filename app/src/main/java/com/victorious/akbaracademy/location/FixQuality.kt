package com.victorious.akbaracademy.location

/** A recent coarse fix still works for prayer times; never silently reuse an old fix. */
internal fun usableFix(latitude: Double, longitude: Double, accuracyMeters: Float, ageNanos: Long): Boolean =
    latitude in -90.0..90.0 && longitude in -180.0..180.0 &&
        accuracyMeters.isFinite() && accuracyMeters > 0f && accuracyMeters <= 25_000f &&
        ageNanos in 0L..120_000_000_000L
