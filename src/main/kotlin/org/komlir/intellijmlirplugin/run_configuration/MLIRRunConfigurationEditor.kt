package org.komlir.intellijmlirplugin.run_configuration

import com.intellij.execution.configuration.EnvironmentVariablesComponent
import com.intellij.openapi.fileChooser.FileChooserDescriptor
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import java.awt.GridLayout
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel

class MLIRRunConfigurationEditor : SettingsEditor<MLIRRunConfiguration>() {
    private val fileField = TextFieldWithBrowseButton()
    private val showAllProcessesOutputField = JCheckBox("Show all processes outputs")
    private val recursiveField = JCheckBox("Include subfolders", true)
    private val environmentField = EnvironmentVariablesComponent()
    private val panel = JPanel(GridLayout(5, 1))

    init {
        panel.add(JLabel("MLIR file or folder:"))
        panel.add(fileField)
        panel.add(recursiveField)
        panel.add(showAllProcessesOutputField)
        panel.add(environmentField)
    }

    override fun resetEditorFrom(s: MLIRRunConfiguration) {
        fileField.text = s.file ?: ""
        recursiveField.isSelected = s.recursive
        showAllProcessesOutputField.isSelected = s.showAllProcessesOutput
        environmentField.envs = LinkedHashMap(s.envs)
        environmentField.isPassParentEnvs = s.isPassParentEnvs
    }

    override fun applyEditorTo(s: MLIRRunConfiguration) {
        s.file = fileField.text
        s.recursive = recursiveField.isSelected
        s.showAllProcessesOutput = showAllProcessesOutputField.isSelected
        s.envs = LinkedHashMap(environmentField.envs)
        s.isPassParentEnvs = environmentField.isPassParentEnvs
        s.updateSettings()
    }

    override fun createEditor(): JComponent {
        fileField.addBrowseFolderListener(
            null,
            FileChooserDescriptor(true, true, false, false, false, false)
                .withTitle("Select MLIR File or Folder"),
        )
        return panel
    }
}