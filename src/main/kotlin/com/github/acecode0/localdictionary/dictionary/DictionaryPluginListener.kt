package com.github.acecode0.localdictionary.dictionary

import com.intellij.ide.plugins.DynamicPluginListener
import com.intellij.ide.plugins.IdeaPluginDescriptor

class DictionaryPluginListener : DynamicPluginListener {
    override fun pluginUnloaded(pluginDescriptor: IdeaPluginDescriptor, isUpdate: Boolean) {
        if (!isUpdate && pluginDescriptor.pluginId.idString == PLUGIN_ID) {
            DictionaryDatabase.deleteBundledCache()
        }
    }

    private companion object {
        const val PLUGIN_ID = "com.github.acecode0.localdictionary"
    }
}
