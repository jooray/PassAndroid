package org.ligi.passandroid.reader

import org.json.JSONObject

fun JSONObject.getBarcodeJson(): JSONObject? {
    if (has("barcode")) {
        return optJSONObject("barcode")
    }

    if (has("barcodes")) {
        optJSONArray("barcodes")?.let { array ->
            if (array.length() > 0) {
                return array.optJSONObject(0)
            }
        }
    }

    return null
}
