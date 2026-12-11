ThisBuild / scalaVersion := "3.3.6"

lazy val root = project
  .in(file("."))
  .settings(
    name := "projet-a-evaluateur",
    libraryDependencies += "org.scalameta" %% "munit" % "1.1.0" % Test,
    // Lance le programme dans le dossier du projet (pour les chemins relatifs comme data/...).
    Compile / run / fork := true
  )
