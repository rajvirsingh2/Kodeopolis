package org.example.kodeopolis.ui

import javax.swing.JFileChooser

actual class FilePickerFactory {
    actual fun pickDirectory(onPathSelected: (String) -> Unit) {
        val chooser=JFileChooser()
        chooser.fileSelectionMode=JFileChooser.DIRECTORIES_ONLY
        val result=chooser.showOpenDialog(null)
        if(result==JFileChooser.APPROVE_OPTION){
            onPathSelected(chooser.selectedFile.absolutePath)
        }
    }
}