addSbtPlugin("com.lightbend.paradox" % "sbt-paradox-theme" % "0.10.7")
addSbtPlugin("com.lightbend.paradox" % "sbt-paradox" % "0.10.7")
addSbtPlugin("com.github.sbt" % "sbt-site-paradox" % "1.7.0")

resolvers += "asc-de-local" at "https://artifactory.boschdevcloud.com/artifactory/asc-de-generic-local/"
addSbtPlugin("com.bosch.asc.chatbot" % "sbt-eerulli" % "0.1.6")