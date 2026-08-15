package com.github.acecode0.localdictionary.documentation

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@Service(Service.Level.APP)
@State(name = "LocalDictionaryDocumentationSettings", storages = [Storage("localDictionary.xml")])
class DictionaryDocumentationSettings : PersistentStateComponent<DictionaryDocumentationSettings.State> {
    data class State(
        var quickDocumentationEnabled: Boolean = true,
        var statusBarEnabled: Boolean = true,
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    var quickDocumentationEnabled: Boolean
        get() = state.quickDocumentationEnabled
        set(value) {
            state.quickDocumentationEnabled = value
        }

    var statusBarEnabled: Boolean
        get() = state.statusBarEnabled
        set(value) {
            state.statusBarEnabled = value
        }
}
