package one.wabbit.data

import one.wabbit.noglobals.RequiresGlobalState
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
internal actual object StableNameStore {
    private data class Entry(val token: StableName.Token, val referent: PlatformWeakReference<Any>)

    @RequiresGlobalState
    private val nextId = AtomicLong(1L)
    @RequiresGlobalState
    private val buckets = AtomicReference<Map<Int, List<Entry>>>(emptyMap())
    private val nullToken = StableName.Token(0)

    @RequiresGlobalState
    actual fun of(value: Any?): StableName.Token {
        if (value == null) return nullToken
        val hash = platformIdentityHashCode(value)
        while (true) {
            val snapshot = buckets.load()
            val bucket = snapshot[hash].orEmpty()
            val alive = ArrayList<Entry>(bucket.size + 1)
            var found: StableName.Token? = null
            for (entry in bucket) {
                val referent = entry.referent.get()
                if (referent != null) {
                    alive += entry
                    if (referent === value) {
                        found = entry.token
                    }
                }
            }
            if (found != null) {
                if (alive.size != bucket.size) {
                    val updated = snapshot.withBucket(hash, alive)
                    if (!buckets.compareAndSet(snapshot, updated)) continue
                }
                return found
            }

            val token = StableName.Token(nextId.fetchAndAdd(1L))
            alive += Entry(token, PlatformWeakReference(value))
            val updated = snapshot.withBucket(hash, alive)
            if (buckets.compareAndSet(snapshot, updated)) {
                return token
            }
        }
    }

    @RequiresGlobalState
    actual fun sweep() {
        while (true) {
            val snapshot = buckets.load()
            val updated = snapshot.swept()
            if (updated == snapshot || buckets.compareAndSet(snapshot, updated)) {
                return
            }
        }
    }

    @RequiresGlobalState
    private fun Map<Int, List<Entry>>.withBucket(hash: Int, bucket: List<Entry>): Map<Int, List<Entry>> {
        val next = toMutableMap()
        if (bucket.isEmpty()) {
            next.remove(hash)
        } else {
            next[hash] = bucket
        }
        return next
    }

    @RequiresGlobalState
    private fun Map<Int, List<Entry>>.swept(): Map<Int, List<Entry>> {
        var changed = false
        val next = mutableMapOf<Int, List<Entry>>()
        for ((hash, bucket) in this) {
            val alive = bucket.filter { it.referent.get() != null }
            if (alive.isNotEmpty()) {
                next[hash] = alive
            }
            if (alive.size != bucket.size) {
                changed = true
            }
        }
        return if (changed) next else this
    }
}
