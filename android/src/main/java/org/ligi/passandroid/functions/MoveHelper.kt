package org.ligi.passandroid.functions

import android.app.Activity
import android.view.View
import com.google.android.material.snackbar.Snackbar
import org.ligi.passandroid.R
import org.ligi.passandroid.model.PassClassifier
import org.ligi.passandroid.model.pass.Pass

fun moveWithUndoSnackbar(passClassifier: PassClassifier, pass: Pass, topic: String, activity: Activity) {
    val oldTopic = passClassifier.getTopic(pass, "")

    val anchor: View = activity.findViewById(R.id.fab_add_pass) ?: activity.findViewById(android.R.id.content)
    Snackbar.make(anchor, activity.getString(R.string.pass_moved_to, topic), Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) { passClassifier.moveToTopic(pass, oldTopic) }
            .show()
    passClassifier.moveToTopic(pass, topic)
}
