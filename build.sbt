import sbtcrossproject.CrossProject

def module(identifier: Option[String]): CrossProject = {
  CrossProject(identifier.getOrElse("root"), file(identifier.fold(".")("modules/" + _)))(JVMPlatform, JSPlatform)
    .crossType(CrossType.Pure)
    .withoutSuffixFor(JVMPlatform)
    .build()
    .settings(
      Compile / scalacOptions ++= "-source:future" :: "-rewrite" :: "-new-syntax" :: "-Wunused:all" :: Nil,
      name := "backmail" + identifier.fold("")("-" + _)
    )
}

inThisBuild(
  Def.settings(
    developers := List(Developer("taig", "Niklas Klein", "mail@taig.io", uri("https://taig.io/"))),
    dynverVTagPrefix := false,
    homepage := Some(uri("https://github.com/taig/backmail/")),
    licenses := List("MIT" -> uri("https://raw.githubusercontent.com/taig/backmail/main/LICENSE")),
    organization := "io.taig",
    organizationHomepage := Some(uri("https://taig.io/")),
    scalaVersion := Version.Scala,
    versionScheme := Some("early-semver")
  )
)

lazy val root = module(identifier = None)
  .enablePlugins(BlowoutYamlPlugin)
  .settings(noPublishSettings)
  .settings(
    blowoutGenerators ++= {
      val workflows = file(".github") / "workflows"

      BlowoutYamlGenerator.lzy(workflows / "main.yml", GithubActionsGenerator.main(Version.Java)) ::
        BlowoutYamlGenerator.lzy(workflows / "pull-request.yml", GithubActionsGenerator.pullRequest(Version.Java)) ::
        BlowoutYamlGenerator.lzy(workflows / "tag.yml", GithubActionsGenerator.tag(Version.Java)) ::
        Nil
    }
  )
  .aggregate(modules *)

/** Every module that cross builds: what there is to test, once per platform. */
lazy val modules: List[CrossProject] = List(
  core
)

lazy val core = module(identifier = Some("core"))
  .settings(
    libraryDependencies ++=
      "org.scalameta" %% "munit" % Version.MUnit % "test" ::
        Nil
  )

// One CI job per platform. `testFull` because `test` in sbt 2 is testQuick and would report most of this as nothing to
// run.
addCommandAlias("testJVM", modules.map(_.jvm.id + "/testFull").mkString("; "))
addCommandAlias("testJS", modules.map(_.js.id + "/testFull").mkString("; "))
