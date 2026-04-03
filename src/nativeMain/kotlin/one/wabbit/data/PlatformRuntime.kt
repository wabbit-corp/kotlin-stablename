@file:OptIn(kotlin.experimental.ExperimentalNativeApi::class)

package one.wabbit.data

import kotlin.native.identityHashCode
import kotlin.native.ref.WeakReference

internal actual class PlatformWeakReference<T : Any> actual constructor(referent: T) {
    private val delegate = WeakReference(referent)

    actual fun get(): T? = delegate.get()
}

internal actual fun platformIdentityHashCode(value: Any?): Int = value?.identityHashCode() ?: 0
