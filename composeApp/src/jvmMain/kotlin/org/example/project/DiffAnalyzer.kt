package org.example.project

class DiffAnalyzer {
    public fun analyze(code: String): String {
        var result = ""
        for (line in code.lines()) {
            result += "+    $line\n"
        }

        return result
    }
}