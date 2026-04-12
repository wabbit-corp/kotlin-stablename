package one.wabbit.data

import one.wabbit.noglobals.RequiresGlobalState
import java.lang.ref.ReferenceQueue
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@OptIn(RequiresGlobalState::class)
internal actual object StableNameStore {
    private val queue = ReferenceQueue<Any>()
    @RequiresGlobalState
    private val ids = AtomicLong(1L)
    @RequiresGlobalState
    private val map = ConcurrentHashMap<WeakKey, StableName.Token>()
    private val nullToken = StableName.Token(0)

    actual fun of(value: Any?): StableName.Token {
        if (value == null) return nullToken
        expungeStale()
        val key = WeakKey(value, queue)
        return map.computeIfAbsent(key) { StableName.Token(ids.getAndIncrement()) }
    }

    actual fun sweep() = expungeStale()

    private fun expungeStale() {
        var ref = queue.poll()
        while (ref != null) {
            map.remove(ref)
            ref = queue.poll()
        }
    }

    private class WeakKey(referent: Any, queue: ReferenceQueue<Any>) : WeakReference<Any>(referent, queue) {
        private val hash = System.identityHashCode(referent)

        override fun hashCode(): Int = hash

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is WeakKey) return false
            if (hash != other.hash) return false
            val a = get() ?: return false
            val b = other.get() ?: return false
            return a === b
        }
    }
}
