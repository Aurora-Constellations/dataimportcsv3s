# dataimportcsv3s

Shared Scala data models and supporting code for Aurora, built for Scala.js and the JVM.

## Use in an Aurora build

The public Maven repository is the default for Aurora builds. Add its resolver to `build.sbt` and pin a published version.

```scala
ThisBuild / resolvers += "Aurora SJS Models" at
  "https://raw.githubusercontent.com/Aurora-Constellations/dataimportcsv3s/aurora-sjs-maven"

libraryDependencies += "com.aurora.sjs" %%% "dataimportcsv3s" % "0.1.0-dev.<commit-sha>"
```

Use `%%` for the JVM build. The published version uses the full commit SHA of an Aurora SJS Models source commit. The package can be downloaded anonymously.

### Optional GitHub Packages setup

If you prefer GitHub Packages, replace the public resolver above with this one and add the credentials block in `build.sbt`. Both resolvers use the same dependency coordinates. Pick a version listed for the platform you need. [Scala.js package](https://github.com/Aurora-Constellations/dataimportcsv3s/packages/3459616) · [JVM package](https://github.com/Aurora-Constellations/dataimportcsv3s/packages/3459617)

```scala
ThisBuild / resolvers += "Aurora GitHub Packages" at
  "https://maven.pkg.github.com/aurora-constellations/dataimportcsv3s"

ThisBuild / credentials += Credentials(
  "GitHub Package Registry",
  "maven.pkg.github.com",
  sys.env("GITHUB_PACKAGES_USER"),
  sys.env("GITHUB_PACKAGES_TOKEN")
)
```

Before starting sbt, each developer sets `GITHUB_PACKAGES_USER` to their own GitHub username and `GITHUB_PACKAGES_TOKEN` to a classic personal access token from that same account with `read:packages`. GitHub Packages requires a token for Maven downloads even when the package is public. GitHub users outside the organization can download this public package with their own credentials too. [GitHub’s Maven authentication guide](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-apache-maven-registry#authenticating-to-github-packages)

## Build and publish

Run `sbt test` with JDK 17 and Node.js installed. GitHub Actions tests each push to `aurora-sjs-main` and publishes both platform builds to `aurora-sjs-maven`. After that succeeds, a separate workflow publishes the same version to GitHub Packages.
