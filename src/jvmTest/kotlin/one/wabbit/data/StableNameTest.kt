package one.wabbit.data

import java.lang.ref.WeakReference
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StableNameTest {
    @Test
    fun does_not_keep_referent_alive_best_effort() {
        var obj: Any? = Any()
        val weak = WeakReference(obj)
        val token = StableName.of(obj!!) // create a name, drop strong refs to obj
        obj = null

        // Try to encourage GC without being precious about it.
        repeat(100) {
            System.gc()
            if (weak.get() == null) return@repeat
            Thread.sleep(5)
        }
        StableName.sweep()
        assertNull(weak.get(), "Referent should be collectible; StableName must not retain it")
        // Token remains usable and comparable
        assertEquals(token, token)
    }

    @Test
    fun concurrent_name_requests_canonicalize_to_one_token() {
        val o = Any()
        val set = Collections.synchronizedSet(mutableSetOf<StableName<Any>>())
        val pool = Executors.newFixedThreadPool(8)
        val start = CountDownLatch(1)
        repeat(8) {
            pool.submit {
                start.await()
                repeat(10_000) { set += StableName.of(o) }
            }
        }
        start.countDown()
        pool.shutdown()
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS))
        assertEquals(1, set.size)
    }
}
