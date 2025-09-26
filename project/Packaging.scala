/*
 * > Copyright (c) 2025-2026 Robert Bosch GmbH and its subsidiaries.
 * > This program and the accompanying materials are made available under
 * > the terms of the Bosch Internal Open Source License v4
 * > which accompanies this distribution, and is available at
 * > http://bios.intranet.bosch.com/bioslv4.txt
 */

import sbt.Keys.*
import sbt.{Credentials, Def, *}
import sbtassembly.AssemblyPlugin.autoImport.*
import sbtrelease.ReleasePlugin.autoImport

object Packaging {
  lazy val packageSettings: Seq[Def.Setting[?]] = Seq(

    /** sbt-assembly basic plugin configuration
     *
     * Configuration for creating assemblies/fat/uber jars
     * To generate an assembly jar locally run `sbt assembly`.
     *
     * To publish a fat jar as part of the publish / release task you can either:
     *  - add addArtifact(assembly / artifact, assembly) to settings of this project in the build.sbt
     *  - run set addArtifact(assembly / artifact, assembly) in the sbt console, then run sbt. publish
     *
     * Prerequisite: {{{import sbtassembly.AssemblyPlugin.autoImport.*}}}
     *
     */
    // see a new identifier for the assembly artifact, to avoid conflicts with default ones
    assembly / artifact := {
      val art = (Compile / packageBin / artifact).value
      art.withClassifier(Some("assembly"))
    },

    /*
    * This is a custom merge strategy for the assembly plugin.
    * It defines how to handle conflicts when merging files during building a fat jar.
    * see: https://github.com/sbt/sbt-assembly#merge-strategy &
    * https://stackoverflow.com/questions/25144484/sbt-assembly-deduplication-found-error
    *
    * Apart from conflicting files in META-INF and module-info.class (introduced by shared dependencies),
    * conflicts could arise if:
    *   - multiple subprojects depend on another subproject, that subproject's resources can cause conflicts
    *       --> MergeStrategy.first or last are appropriate (keep only one version, since they are all the same)
    *   - multiple subprojects contain resources with the same name, e.g., subproject1/resources/test1.txt & subproject1/resources/test1.txt
    *       --> either change path to resources or use appropriate merge strategy (if file content is different, first or last might not be appropriate)
     */
    assembly / assemblyMergeStrategy := {
      // handle conflicting classes & packages
      case PathList("META-INF", xs*) => MergeStrategy.discard
      case x if x.endsWith("module-info.class") => MergeStrategy.discard

      // for all other files, keep default merging strategy
      case x =>
        val oldStrategy = (assembly / assemblyMergeStrategy).value
        oldStrategy(x)
    },

    /*
    adjust the name of the assembly jar such that it fits the versioning scheme used by sbt publish.
    this is to guarantee that `show assembly / assemblyJarName`
    returns exactly the same name as the published artifact
    */

    assembly / assemblyJarName :=
      s"${name.value}_${scalaBinaryVersion.value}-${version.value}-assembly.jar",

    /** Publish configuration
     *
     * Publish configuration sets implicit definition to be used with
     * `UniversalDeployPlugin` as well as the dependency on universal:publish
     *
     * Enable plugin in build.sbt per project via
     * {{{enablePlugins(UniversalDeployPlugin)}}}
     *
     * publishArtifact: Boolean flag to decide if artifact is published
     * publishTo: Defines publishTo tasks target repositories
     */
    homepage := Some(
      url("https://github.boschdevcloud.com/bios-asc/machine-conn-pipelines/")
    ),
    publish / skip := false,
    ThisBuild / publishTo := Some(
      "Artifactory Realm" at "https://artifactory.boschdevcloud.com/artifactory/asc-de-generic-local/"
    ),
    publishConfiguration := publishConfiguration.value.withOverwrite(true),
    publishLocalConfiguration := publishLocalConfiguration.value.withOverwrite(true),
    autoImport.releaseIgnoreUntrackedFiles := true,
    credentials += Credentials(Path.userHome / ".sbt" / ".credentials"),
    publishMavenStyle := true,
    ThisBuild / versionScheme := Some("early-semver"),
    scmInfo := Some(
      ScmInfo(
        url("https://github.boschdevcloud.com/bios-asc/machine-conn-pipelines"),
        "scm:git:ssh://git@github.boschdevcloud.com/bios-asc/machine-conn-pipelines.git"
      )
    ),
    licenses := Seq(
      "Bosch Internal Open Source License v4" -> url(
        "http://bios.intranet.bosch.com/bioslv4.txt"
      )
    )
  )
}
