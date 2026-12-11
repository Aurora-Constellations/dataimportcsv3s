# Aurora SJS Models

Shared Scala data models and supporting code for Aurora, built for Scala.js and the JVM.

## Use in an Aurora build

Add the public Maven repository and pin a published version in `build.sbt`:

```scala
resolvers += "Aurora SJS Models" at
  "https://raw.githubusercontent.com/Aurora-Constellations/aurora-sjs-models/aurora-sjs-maven"

libraryDependencies += "com.aurora.sjs" %%% "aurora-sjs-models" % "0.1.0-dev.<commit-sha>"
```

Use `%%` for the JVM build. The published version uses the full commit SHA of an Aurora SJS Models source commit. The package can be downloaded anonymously.

## Build and publish

Run `sbt test` with JDK 17 and Node.js installed. GitHub Actions tests each push to `aurora-sjs-main` and publishes both platform builds to `aurora-sjs-maven`.

## Source provenance

The initial source snapshot came from [the upstream library at commit `86c8485`](https://github.com/yash-a-18/dataimportcsv3s/commit/86c8485da449cef2f55bb31f6d50fdebf46839e8).
