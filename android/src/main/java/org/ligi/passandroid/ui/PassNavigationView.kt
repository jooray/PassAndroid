package org.ligi.passandroid.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import android.widget.TextView
import androidx.core.net.toUri
import com.google.android.material.navigation.NavigationView
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.ligi.passandroid.R
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.support.SupportCheckout

class PassNavigationView(context: Context, attrs: AttributeSet) : NavigationView(context, attrs), KoinComponent {

    val passStore: PassStore by inject()

    var onBackupRequested: (() -> Unit)? = null
    var onRestoreRequested: (() -> Unit)? = null

    private fun getIntent(id: Int) = when (id) {
        R.id.menu_settings -> Intent(context, PreferenceActivity::class.java)
        R.id.menu_support -> intentFromUrl(SupportCheckout.urlForContext(context, SupportCheckout.REF_MENU))
        R.id.menu_github -> intentFromUrl("https://cypherpunk.today/passandroid-nu")
        R.id.menu_share -> Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, "PassAndroid-NU — https://cypherpunk.today/passandroid-nu")
            type = "text/plain"
        }
        else -> null
    }

    private fun intentFromUrl(url: String) = Intent(Intent.ACTION_VIEW).apply { data = url.toUri() }

    @SuppressLint("RestrictedApi")
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_backup -> {
                    onBackupRequested?.invoke()
                    true
                }
                R.id.menu_restore -> {
                    onRestoreRequested?.invoke()
                    true
                }
                else -> getIntent(item.itemId)?.let {
                    context.startActivity(it)
                    true
                } ?: false
            }
        }

        passStoreUpdate()
    }

    fun passStoreUpdate() {
        val header = getHeaderView(0) ?: return
        val passCount = passStore.passMap.size
        val passCountHeader = header.findViewById<TextView>(R.id.pass_count_header)
        passCountHeader?.text = context.getString(R.string.passes_nav, passCount)

        val topicCount = passStore.classifier.getTopics().size
        val topicCountHeader = header.findViewById<TextView>(R.id.topic_count_header)
        topicCountHeader?.text = context.getString(R.string.categories_nav, topicCount)
    }
}
