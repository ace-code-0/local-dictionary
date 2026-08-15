package com.github.acecode0.localdictionary.status

import com.github.acecode0.localdictionary.dictionary.DictionaryLookupResult
import com.intellij.openapi.components.Service
import java.util.concurrent.CopyOnWriteArraySet

data class DictionaryStatusSnapshot(
    val text: String,
    val tooltip: String,
    val hasError: Boolean,
)

@Service(Service.Level.APP)
class DictionaryStatus {
    private val listeners = CopyOnWriteArraySet<() -> Unit>()

    @Volatile
    private var snapshot = DEFAULT_SNAPSHOT

    fun reportDefinition(word: String, translation: String) {
        update(
            DictionaryStatusSnapshot(
                "$word: ${translation.replace("\n", " · ")}",
                "$word: $translation",
                false,
            ),
        )
    }

    fun reportDefinitions(result: DictionaryLookupResult) {
        val formatted = result.definitions.joinToString(" · ") { (word, translation) ->
            "[$word] ${translation.replace("\n", " ")}"
        }
        update(DictionaryStatusSnapshot(formatted, formatted, false))
    }

    fun reportMissing() {
        update(DictionaryStatusSnapshot("未找到", "未找到词典释义", false))
    }

    fun reportError(error: Throwable) {
        update(DictionaryStatusSnapshot("错误", error.message ?: error.javaClass.simpleName, true))
    }

    fun clear() {
        update(DEFAULT_SNAPSHOT)
    }

    fun current(): DictionaryStatusSnapshot = snapshot

    fun addListener(listener: () -> Unit): AutoCloseable {
        listeners.add(listener)
        return AutoCloseable { listeners.remove(listener) }
    }

    private fun update(next: DictionaryStatusSnapshot) {
        snapshot = next
        listeners.forEach { it() }
    }

    private companion object {
        val DEFAULT_SNAPSHOT = DictionaryStatusSnapshot("Local Dictionary", "Local Dictionary", false)
    }
}
