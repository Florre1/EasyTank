package com.tankapp.app.util

import android.content.Intent
import android.net.Uri

/**
 * Builds an ACTION_VIEW geo-search intent for the station detail sheet's
 * "Route" button (design doc: "-> Google Maps Intent mit geo:-URI"). Uses an
 * address query rather than coordinates since the mock station data has no
 * real lat/lng yet - a real Tankerkönig-backed StationRepository would carry
 * coordinates and could build a precise `geo:lat,lng` URI instead.
 */
fun mapsSearchIntent(addressQuery: String): Intent =
    Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(addressQuery)))
