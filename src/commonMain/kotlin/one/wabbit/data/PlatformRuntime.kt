package one.wabbit.data

internal expect class PlatformWeakReference<T : Any>(referent: T) {
    fun get(): T?
}

internal expect fun platformIdentityHashCode(value: Any?): Int
