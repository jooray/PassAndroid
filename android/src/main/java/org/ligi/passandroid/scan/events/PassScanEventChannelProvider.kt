package org.ligi.passandroid.scan.events

import org.ligi.passandroid.functions.conflatedSharedFlow

class PassScanEventChannelProvider {
    val channel = conflatedSharedFlow<PassScanEvent>()
}