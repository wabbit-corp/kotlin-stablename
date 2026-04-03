package one.wabbit.data

import java.lang.ref.WeakReference

internal actual class PlatformWeakReference<T : Any> actual constructor(referent: T) {
    private val delegate = WeakReference(referent)

    actual fun get(): T? = delegate.get()
}

internal actual fun platformIdentityHashCode(value: Any?): Int = System.identityHashCode(value)
