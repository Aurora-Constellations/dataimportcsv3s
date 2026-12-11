# dataimportcsv3s

Shared Scala data models and supporting code for Aurora, built for Scala.js and the JVM.

## Use in an Aurora build

Add the public Maven repository and pin a published version in `build.sbt`:

```scala
resolvers += "Aurora SJS Models" at
  "https://raw.githubusercontent.com/Aurora-Constellations/dataimportcsv3s/aurora-sjs-maven"

libraryDependencies += "com.aurora.sjs" %%% "dataimportcsv3s" % "0.1.0-dev.<commit-sha>"
```

Use `%%` for the JVM build. The published version uses the full commit SHA of an Aurora SJS Models source commit. The package can be downloaded anonymously.

## Build and publish

Run `sbt test` with JDK 17 and Node.js installed. GitHub Actions tests each push to `aurora-sjs-main` and publishes both platform builds to `aurora-sjs-maven`.
