package one.wabbit.data

/**
 * StableName analogue.
 * - Two StableNames are equal iff they were produced (while live) for the same object instance.
 * - StableNames don't keep the referent alive (weak keys).
 * - Equality/hash are stable for the lifetime of the token; not stable across processes.
 */
class StableName<out A> internal constructor(internal val token: Token) {
    override fun equals(other: Any?): Boolean = other is StableName<*> && this.token === other.token

    override fun hashCode(): Int = token.id.hashCode()

    override fun toString(): String = "StableName(${token.id})"

    internal class Token internal constructor(internal val id: Long)

    companion object {
        fun <A> of(value: A): StableName<A> = StableName(StableNameStore.of(value))

        fun sweep() = StableNameStore.sweep()
    }
}

internal expect object StableNameStore {
    fun of(value: Any?): StableName.Token

    fun sweep()
}
