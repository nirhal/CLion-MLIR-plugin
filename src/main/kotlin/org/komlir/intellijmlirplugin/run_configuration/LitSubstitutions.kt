package org.komlir.intellijmlirplugin.run_configuration

import java.io.File

/**
 * Best-effort lit substitutions, read textually from `lit.local.cfg` / `lit.cfg.py` files
 * (no Python is executed). Only literal pairs are understood:
 *
 *     config.substitutions.insert(0, ("%name", "expansion"))
 *     config.substitutions.append(("%name", "expansion"))
 */
object LitSubstitutions {
    private val pair = Regex(
        """substitutions\s*\.\s*(?:insert\s*\(\s*(\d+)\s*,|append\s*\()\s*\(\s*(["'])(%[^"']+)\2\s*,\s*(["'])(.*?)\4\s*\)""")
    private val configNames = listOf("lit.cfg.py", "lit.local.cfg")

    /** Substitutions in priority order: the config closest to the test wins. */
    fun forFile(path: String): List<Pair<String, String>> {
        val result = linkedMapOf<String, String>()
        var dir: File? = File(path).absoluteFile.parentFile
        var depth = 0
        while (dir != null && depth++ < 32) {
            for (name in configNames.reversed()) { // lit.local.cfg before lit.cfg.py within a directory
                val cfg = File(dir, name)
                if (cfg.isFile) parse(cfg.readText()).forEach { (k, v) -> result.putIfAbsent(k, v) }
            }
            if (File(dir, "lit.cfg.py").isFile) break // test suite root
            dir = dir.parentFile
        }
        return result.map { it.key to it.value }
    }

    internal fun parse(text: String): List<Pair<String, String>> =
        text.lineSequence().filterNot { it.trimStart().startsWith("#") }.joinToString("\n")
            .let { src -> pair.findAll(src).map { it.groupValues[3] to it.groupValues[5] }.toList() }

    /** Expands in a single pass so expansions are not re-expanded; `%%` is left for the tokenizer. */
    internal fun expand(text: String, substitutions: List<Pair<String, String>>): String {
        if (substitutions.isEmpty()) return text
        val byKey = substitutions.filter { it.first != "%s" && it.first != "%%" }.toMap()
        if (byKey.isEmpty()) return text
        val alternation = (listOf("%%") + byKey.keys.sortedByDescending { it.length }).joinToString("|") { Regex.escape(it) }
        return Regex(alternation).replace(text) { m -> if (m.value == "%%") m.value else byKey.getValue(m.value) }
    }
}
