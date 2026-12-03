package com.innofy.flightecho.flight.session

import java.util.concurrent.ConcurrentHashMap

class SessionRegistry : AutoCloseable {
    val instances = ConcurrentHashMap<Any, Any>()

    fun <T : Any> register(key: Any, instance: T) {
        instances[key] = instance
    }

    inline fun <reified T : Any> register(instance: T) {
        instances[T::class.java] = instance
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> get(key: Any): T? {
        return instances[key] as? T
    }

    inline fun <reified T : Any> get(): T? {
        return instances[T::class.java] as? T
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> getOrPut(key: Any, factory: () -> T): T {
        return instances.computeIfAbsent(key) { factory() } as T
    }

    inline fun <reified T : Any> getOrPut(noinline factory: () -> T): T {
        return getOrPut(T::class.java, factory)
    }

    fun remove(key: Any) {
        val removed = instances.remove(key)
        if (removed is AutoCloseable) {
            removed.close()
        }
    }

    override fun close() {
        instances.values.forEach { instance ->
            if (instance is AutoCloseable) {
                instance.close()
            }
        }

        instances.clear()
    }
}