package org.ligi.passandroid.testutil

import androidx.appcompat.app.AppCompatDelegate
import org.ligi.passandroid.model.Settings
import org.ligi.passandroid.model.comparator.PassSortOrder
import java.io.File

class FakeSettings : Settings {
    var sortOrderValue = PassSortOrder.DATE_ASC
    var condensedMode = false
    var automaticLight = false
    var nightModeValue = AppCompatDelegate.MODE_NIGHT_NO

    override fun getSortOrder() = sortOrderValue
    override fun getPassesDir() = File("")
    override fun getStateDir() = File("")
    override fun isCondensedModeEnabled() = condensedMode
    override fun isAutomaticLightEnabled() = automaticLight
    override fun getNightMode() = nightModeValue
}
