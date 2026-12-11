import org.scalajs.linker.interface.ModuleKind

ThisBuild / organization := "com.aurora.sjs"
ThisBuild / scalaVersion := DependencyVersions.scalaVersion
ThisBuild / version := sys.env.getOrElse("AURORA_SJS_VERSION", "0.1.0-dev")
ThisBuild / homepage := Some(url("https://github.com/Aurora-Constellations/aurora-sjs-models"))
ThisBuild / publishMavenStyle := true
ThisBuild / publishTo := sys.env.get("AURORA_SJS_MAVEN_DIR").map { directory =>
  Resolver.file("Aurora SJS Maven", file(directory).getCanonicalFile)(Resolver.mavenStylePatterns)
}

lazy val root = project.in(file("."))
  .aggregate(auroraSjsModels.js, auroraSjsModels.jvm)
  .settings(
    name := "Aurora SJS Models",
    publish / skip := true
  )

lazy val auroraSjsModels = crossProject(JSPlatform, JVMPlatform)
  .crossType(CrossType.Full)
  .in(file("."))
  .settings(
    name := "Aurora SJS Models",
    moduleName := "aurora-sjs-models",
    scalacOptions ++= Seq("-Yretain-trees", "-Xmax-inlines", "50"),
    libraryDependencies ++= Dependencies.zioJson.value,
    libraryDependencies ++= Dependencies.scalatest.value,
    libraryDependencies += "io.github.cquiroz" %%% "scala-java-time" % "2.5.0"
  )
  .jvmSettings(
    libraryDependencies ++= Dependencies.scalaLogging.value,
    libraryDependencies += Dependencies.betterfiles,
    libraryDependencies += Dependencies.csv3s,
    libraryDependencies += "com.typesafe" % "config" % "1.4.2"
  )
  .jsSettings(
    scalaJSLinkerConfig ~= (_.withModuleKind(ModuleKind.ESModule)),
    resolvers += "Artima Maven Repository" at "https://repo.artima.com/releases",
    libraryDependencies ++= Dependencies.laminar.value,
    scalaJSUseMainModuleInitializer := true
  )
