package com.github.acecode0.localdictionary.dictionary

import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service

@Service(Service.Level.APP)
class DictionaryLookupService : Disposable {
    private val database = DictionaryDatabase.openBundled()

    @Synchronized
    fun lookupIdentifier(identifier: String): List<Pair<String, String>> =
        IdentifierWords.split(identifier).mapNotNull { word ->
            database.lookup(word)?.let { word to it }
        }

    fun lookupResult(identifier: String): DictionaryLookupResult =
        DictionaryLookupResult(identifier, lookupIdentifier(identifier))

    override fun dispose() {
        database.close()
    }
}

data class DictionaryLookupResult(
    val identifier: String,
    val definitions: List<Pair<String, String>>,
)
