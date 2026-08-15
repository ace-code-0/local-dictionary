package com.github.acecode0.localdictionary.documentation

import com.github.acecode0.localdictionary.dictionary.DictionaryLookupService
import com.github.acecode0.localdictionary.dictionary.IdentifierWords
import com.github.acecode0.localdictionary.dictionary.IdentifierAtOffset
import com.intellij.model.Pointer
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.logger
import com.intellij.platform.backend.documentation.DocumentationResult
import com.intellij.platform.backend.documentation.DocumentationTarget
import com.intellij.platform.backend.documentation.DocumentationTargetProvider
import com.intellij.platform.backend.presentation.TargetPresentation
import com.intellij.psi.PsiFile
import com.intellij.psi.SmartPsiElementPointer
import com.intellij.psi.SmartPointerManager
import com.intellij.xml.util.XmlStringUtil
import java.util.concurrent.CancellationException

class LocalDictionaryDocumentationTargetProvider : DocumentationTargetProvider {
    override fun documentationTargets(file: PsiFile, offset: Int): List<DocumentationTarget> {
        val settings = service<DictionaryDocumentationSettings>()
        if (!settings.quickDocumentationEnabled) return emptyList()
        return try {
            val identifier = IdentifierAtOffset.extract(file.text, offset) ?: return emptyList()
            if (IdentifierWords.split(identifier).isEmpty()) return emptyList()

            val result = service<DictionaryLookupService>().lookupResult(identifier)
            if (result.definitions.isEmpty()) emptyList()
            else listOf(LocalDictionaryDocumentationTarget(file, result))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            LOG.warn("Local Dictionary documentation lookup failed", error)
            emptyList()
        }
    }
}

private val LOG = logger<LocalDictionaryDocumentationTargetProvider>()

private class LocalDictionaryDocumentationTarget(
    file: PsiFile,
    private val result: com.github.acecode0.localdictionary.dictionary.DictionaryLookupResult,
) : DocumentationTarget {
    private val filePointer: SmartPsiElementPointer<PsiFile> = SmartPointerManager.createPointer(file)

    override fun createPointer(): Pointer<out DocumentationTarget> =
        Pointer.delegatingPointer(filePointer) { restoredFile ->
            restoredFile?.let { LocalDictionaryDocumentationTarget(it, result) }
        }

    override fun computePresentation(): TargetPresentation =
        TargetPresentation.builder(result.identifier).presentation()

    override fun computeDocumentation(): DocumentationResult {
        return runCatching {
            DocumentationResult.documentation(
                result.definitions.joinToString("<br>", transform = ::formatDefinition),
            )
        }.getOrElse {
            DocumentationResult.documentation("")
        }
    }

    private fun formatDefinition(definition: Pair<String, String>): String {
        val (word, translation) = definition
        return XmlStringUtil.escapeString("[$word] ${translation.replace("\n", "; ")}")
    }
}
