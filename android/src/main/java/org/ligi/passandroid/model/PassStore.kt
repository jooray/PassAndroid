package org.ligi.passandroid.model

import kotlinx.coroutines.flow.MutableSharedFlow
import org.ligi.passandroid.model.pass.Pass
import java.io.File

interface PassStore {

    /** Replays the latest update to new collectors, like the conflated channel it replaces. */
    val updateChannel: MutableSharedFlow<PassStoreUpdateEvent>

    fun save(pass: Pass)

    fun getPassbookForId(id: String): Pass?

    fun deletePassWithId(id: String): Boolean

    fun getPathForID(id: String): File

    val passMap: Map<String, Pass>

    var currentPass: Pass?

    val classifier: PassClassifier

    fun notifyChange()

    fun syncPassStoreWithClassifier(defaultTopic: String)
}
