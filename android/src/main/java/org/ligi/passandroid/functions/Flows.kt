package org.ligi.passandroid.functions

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow

/** Keeps only the newest event and hands it to late collectors; tryEmit never suspends or fails. */
fun <T> conflatedSharedFlow() = MutableSharedFlow<T>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
