/* Copyright (c) 2026 Robert Bosch GmbH and its subsidiaries.
  * This program and the accompanying materials are made available under
  * the terms of the Bosch Internal Open Source License v4
  * which accompanies this distribution, and is available at
  * http://bios.intranet.bosch.com/bioslv4.txt
  */

import com.github.sbt.paradox.material.theme.ParadoxMaterialThemePlugin
import com.github.sbt.paradox.material.theme.ParadoxMaterialThemePlugin.autoImport.paradoxMaterialTheme
import com.lightbend.paradox.sbt.ParadoxPlugin.autoImport.*
import com.typesafe.sbt.site.SitePlugin.autoImport.*
import com.typesafe.sbt.site.SiteScaladocPlugin.autoImport.SiteScaladoc
import sbt.*
import sbt.Keys.*

object CustomParadoxSettings {

  lazy val paradoxSettings: Seq[Def.Setting[?]] =
    ParadoxMaterialThemePlugin.paradoxMaterialThemeSettings ++
      Seq(
        makeSite / mappings ++= Seq(
          file("LICENSE") -> "LICENSE",
          file("src/assets/favicon.ico") -> "favicon.ico"
        ),
        Compile / paradoxMaterialTheme ~= {
          _.withColor("white", "blue")
            .withLogo("assets/bosch-logo.png")
            .withFavicon("assets/bosch-logo.png")
            .withRepository(
              uri("https://github.boschdevcloud.com/bios-asc/machine-conn-pipelines")
            )
            .withCopyright("""
              Copyright <a href="https://www.bosch.in/">© Bosch 2026</a>
            """)
            .withCustomStylesheet("assets/custom.css")
        },
        paradox / sourceDirectory := sourceDirectory.value / "src" / "main" / "paradox",
        paradoxOverlayDirectories := Seq(
          baseDirectory.value / "src" / "main" / "paradox"
        ),
        paradoxIllegalLinkPath := raw".*\.md".r,
        paradoxNavigationDepth := 5,
        paradoxRoots := paradoxRootPatterns,
        paradoxProperties ++= Map(
          "extref.rfc.base_url" -> "http://tools.ietf.org/html/rfc%s"
        ),
        Compile / paradoxProperties ++= Map(
          "scaladoc.com.example.package_name_style" -> "startWithAnycase",
          "extref.rfc.base_url" -> "http://tools.ietf.org/html/rfc%s",
          "scaladoc.akka.base_url" -> "http://doc.akka.io/api/akka/2.4.10",
          "scaladoc.akka.http.base_url" -> "http://doc.akka.io/api/akka-http/10.0.0",
          "project.url" -> "https://developer.lightbend.com/docs/paradox/current/",
          "canonical.base_url" -> "https://developer.lightbend.com/docs/paradox/current/"
        ),
        SiteScaladoc / siteSubdirName := Seq(
          baseDirectory.value / "src" / "main" / "paradox"
        ).toString()
      )

  private val paradoxRootPatterns: List[String] = List(
    "index.html",
  //  "code-coverage-results.html",
  //  "source-data.html"
  )
}