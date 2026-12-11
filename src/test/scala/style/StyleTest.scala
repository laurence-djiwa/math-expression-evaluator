package style

import java.nio.file.{Files, Path, Paths}
import scala.jdk.CollectionConverters.*
import scala.util.Using

// Vérifie les consignes de style du projet (ne pas modifier).
class StyleTest extends munit.FunSuite {

  // Lignes de code d'un fichier source, sans commentaires ni contenu des chaînes.
  private def codeLines(path: Path): List[String] =
    Files.readAllLines(path).asScala.toList
      .filterNot { l =>
        val t = l.trim
        t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")
      }
      .map(l => l.replaceAll("\"[^\"]*\"", "\"\"").split("//").headOption.getOrElse(""))

  private val sources: List[Path] =
    Using.resource(Files.walk(Paths.get("src/main/scala")))(
      _.iterator().asScala.filter(_.toString.endsWith(".scala")).toList
    )

  private val coreSources: List[Path] = sources.filterNot(_.getFileName.toString == "Main.scala")

  private def offending(files: List[Path], forbidden: scala.util.matching.Regex): List[String] =
    for
      file <- files
      line <- codeLines(file)
      if forbidden.findFirstIn(line).isDefined
    yield s"${file.getFileName} : ${line.trim}"

  test("style : ni var, ni return, ni while, ni null, ni throw, ni .get, ni collection mutable") {
    val found = offending(
      sources,
      """\b(var|return|while|null|throw|mutable|asInstanceOf|isInstanceOf)\b|\.get\b(?!\()""".r
    )
    assert(found.isEmpty, s"Mots interdits trouvés :\n${found.mkString("\n")}")
  }

  test("style : pas de boucle impérative dans le cœur (for ... do, foreach)") {
    val found = offending(coreSources, """\bfor\b[^\n]*\bdo\b|\bforeach\b""".r)
    assert(found.isEmpty, s"Boucle impérative dans le cœur :\n${found.mkString("\n")}")
  }

  test("pureté : le cœur n'affiche ni ne lit rien (seul Main.scala le peut)") {
    val found = offending(
      coreSources,
      """\bprintln\b|\bprint\(|\breadLine\b|\bStdIn\b|\bSource\b|\bFiles\b|\bUsing\b|\bSystem\.""".r
    )
    assert(found.isEmpty, s"Effet de bord dans le cœur :\n${found.mkString("\n")}")
  }

  test("structure : Main.scala existe et le cœur est dans un autre fichier") {
    assert(sources.exists(_.getFileName.toString == "Main.scala"), "Main.scala est introuvable")
    assert(coreSources.nonEmpty, "Le cœur doit être dans un fichier distinct de Main.scala")
  }
}
