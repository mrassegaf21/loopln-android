package com.loopln.app.data

import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryRepository<T>(
    initial: List<T>,
    private val getId: (T) -> String,
    private val withId: (T, String) -> T
) {
    private val _items = MutableStateFlow(initial)
    val items: StateFlow<List<T>> = _items.asStateFlow()

    fun save(item: T) {
        _items.update { list ->
            if (getId(item).isBlank()) list + withId(item, UUID.randomUUID().toString())
            else list.map { if (getId(it) == getId(item)) item else it }
        }
    }

    fun delete(id: String) {
        _items.update { list -> list.filterNot { getId(it) == id } }
    }
}

val ActivityRepository = InMemoryRepository<Hangout>(
    emptyList(), { it.id }, { h, id -> h.copy(id = id) }
)

val PlaceRepository = InMemoryRepository<Place>(
    listOf(
        Place(id = "p1", name = "Kopi Dago", location = "Dago, Bandung", note = "Coba menu baru"),
        Place(id = "p2", name = "Tahu Lembang", location = "Lembang", visited = true)
    ),
    { it.id }, { p, id -> p.copy(id = id) }
)

val WishlistRepository = InMemoryRepository<WishItem>(
    listOf(
        WishItem(id = "w1", title = "Nonton konser bareng", note = "Cari tiket dulu"),
        WishItem(id = "w2", title = "Camping akhir semester")
    ),
    { it.id }, { w, id -> w.copy(id = id) }
)