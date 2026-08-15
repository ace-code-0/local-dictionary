package com.github.acecode0.localdictionary.documentation

import com.intellij.openapi.components.service
import com.intellij.openapi.options.Configurable
import com.github.acecode0.localdictionary.status.DictionaryStatus
import com.intellij.ui.dsl.builder.panel
import javax.swing.JCheckBox
import javax.swing.JComponent

class DictionaryDocumentationConfigurable : Configurable {
    private val quickDocumentationCheckBox = JCheckBox("Enable Quick Documentation lookup")
    private val statusBarCheckBox = JCheckBox("Show results in status bar")

    override fun getDisplayName() = "Local Dictionary"

    override fun createComponent(): JComponent = panel {
        row {
            cell(quickDocumentationCheckBox)
        }
        row {
            cell(statusBarCheckBox)
        }
    }.also { reset() }

    override fun isModified(): Boolean {
        val settings = service<DictionaryDocumentationSettings>()
        return quickDocumentationCheckBox.isSelected != settings.quickDocumentationEnabled ||
            statusBarCheckBox.isSelected != settings.statusBarEnabled
    }

    override fun apply() {
        service<DictionaryDocumentationSettings>().apply {
            quickDocumentationEnabled = quickDocumentationCheckBox.isSelected
            statusBarEnabled = statusBarCheckBox.isSelected
        }
        if (!statusBarCheckBox.isSelected) service<DictionaryStatus>().clear()
    }

    override fun reset() {
        service<DictionaryDocumentationSettings>().let { settings ->
            quickDocumentationCheckBox.isSelected = settings.quickDocumentationEnabled
            statusBarCheckBox.isSelected = settings.statusBarEnabled
        }
    }
}
