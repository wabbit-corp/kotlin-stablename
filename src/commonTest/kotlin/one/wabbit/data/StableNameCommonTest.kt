package one.wabbit.data

import kotlin.collections.HashMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotSame

private class CommonBox(val id: Int)

class StableNameCommonTest {
    @Test
    fun same_object_same_name() {
        val o = Any()
        val a = StableName.of(o)
        val b = StableName.of(o)
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
    }

    @Test
    fun different_objects_different_names_even_if_equal_by_value() {
        val x1 = CommonBox(7)
        val x2 = CommonBox(7)
        val a = StableName.of(x1)
        val b = StableName.of(x2)
        assertNotEquals(a, b)
    }

    @Test
    fun null_collapses_to_single_token() {
        val a = StableName.of<Any?>(null)
        val b = StableName.of<Any?>(null)
        assertEquals(a, b)
        assertEquals(0, a.hashCode())
        assertEquals("StableName(0)", a.toString())
    }

    @Test
    fun identity_overrides_value_equality_for_strings() {
        val s1 = charArrayOf('h', 'i').concatToString()
        val s2 = charArrayOf('h', 'i').concatToString()
        assertNotSame(s1, s2)
        assertEquals(s1, s2)
        val n1 = StableName.of(s1)
        val n2 = StableName.of(s2)
        assertNotEquals(n1, n2)
    }

    @Test
    fun usable_as_map_keys() {
        val o = Any()
        val map = HashMap<StableName<Any>, String>()
        val k1 = StableName.of(o)
        map[k1] = "hit"
        val k2 = StableName.of(o)
        assertEquals("hit", map[k2])
    }

    @Test
    fun variance_works() {
        val s = charArrayOf('x').concatToString()
        val a: StableName<String> = StableName.of(s)
        val b: StableName<CharSequence> = StableName.of(s)
        assertEquals(a, b)
    }
}
