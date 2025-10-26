package org.example.project

class DiffAnalyzer {
    fun analyze(code: String, base: String): String {
        var result: String = ""
        var changes = mutableListOf<String>()
        var baseLines = mutableListOf<String>()

        for (line in code.lines()) {
            changes.add(line)
        }
        for (line in base.lines()) {
            baseLines.add(line)
        }

        val filteredChanges = changes.filter { line -> line !in baseLines }
        val filteredBase = baseLines.filter { line -> line !in changes }

        for (line in filteredChanges) {
            result += "+    $line\n"
        }
        for (line in filteredBase) {
            result += "-    $line\n"
        }


        return result
    }
}