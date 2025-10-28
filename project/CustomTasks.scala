/*
 * Copyright (c) 2018-2024 Robert Bosch GmbH and its subsidiaries.
 * This program and the accompanying materials are made available under
 * the terms of the Bosch Internal Open Source License v4
 * which accompanies this distribution, and is available at
 * http://bios.intranet.bosch.com/bioslv4.txt
 */

import sbt.Keys.*
import sbt.{AutoPlugin, Setting, sbtSlashSyntaxRichScopeFromScoped, taskKey}
import sbtassembly.AssemblyKeys.{assembly, assemblyJarName}

/** defines custom sbt tasks; extends AutoPlugin so that commands are runnable
 * via sbt shell, e.g., during the build process
 */
object CustomTasks extends AutoPlugin {

  /** task definition: generate the full path to the published assembly artifact
   * of this project
   */
  lazy val generateArtifactUrl =
    taskKey[String]("Return the full URL of the published artifact")

  /** add custom tasks to the project
   */
  override lazy val projectSettings: Seq[Setting[?]] = Seq(
    /** implementation of generateArtifactUrl task:
     *   - stitch together all project elements that make up the artifact URL
     *   - clean some outputs if required
     *   - this depends on the customized assembly / assemblyJarName setting
     *     (see Settings)
     */
    generateArtifactUrl := {
      val artifactoryOpt = publishTo.value
      val org = organization.value
      val projectName = name.value
      val scalaVersion = scalaBinaryVersion.value
      val projectVersion = version.value
      val scalaVer = (assembly / assemblyJarName).value

      val artifactory: String = artifactoryOpt
        .map(_.toString())
        .map(_.split("Artifactory Realm: ")(1)) match {
        case Some(art) => art
        case None =>
          throw new Exception(
            "Artifactory URL not found or not properly formatted"
          )
      }

      val prefix: String = artifactory + org.replace(".", "/")

      s"$prefix/${projectName}_$scalaVersion/$projectVersion/$scalaVer"

    }
  )
}