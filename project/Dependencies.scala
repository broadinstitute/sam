import sbt._

object Dependencies {
  val akkaV = "2.6.19"
  val akkaHttpV = "10.2.9"
  val jacksonV = "2.22.4"
  val jacksonAnnotationsV = "2.22"
  val scalaLoggingV = "3.9.6"
  val scalaTestV = "3.2.20"
  val scalaCheckV = "1.20.0"
  val scalikejdbcVersion = "3.4.2"
  val postgresDriverVersion = "42.7.15"
  val sentryVersion = "6.15.0"
  val nettyV = "4.2.19.Final"

  val workbenchLibV = "242a83f" // If updating this, make sure googleStorageLocal in test dependencies is up-to-date
  val workbenchUtilV = s"0.10-$workbenchLibV"
  val workbenchUtil2V = s"1.1-$workbenchLibV"
  val workbenchModelV = s"0.21-$workbenchLibV"
  val workbenchGoogleV = s"0.36-$workbenchLibV"
  val workbenchGoogle2V = s"0.44-$workbenchLibV"
  val workbenchNotificationsV = s"2.1-$workbenchLibV"
  val workbenchOauth2V = s"0.12-$workbenchLibV"
  val monocleVersion = "2.0.5"
  val crlVersion = "1.2.42-SNAPSHOT"
  val tclVersion = "1.1.79-SNAPSHOT"
  val slf4jVersion = "2.0.6"

  val excludeAkkaActor = ExclusionRule(organization = "com.typesafe.akka", name = "akka-actor_2.12")
  val excludeAkkaProtobufV3 = ExclusionRule(organization = "com.typesafe.akka", name = "akka-protobuf-v3_2.12")
  val excludeAkkaStream = ExclusionRule(organization = "com.typesafe.akka", name = "akka-stream_2.12")
  val excludeWorkbenchUtil = ExclusionRule(organization = "org.broadinstitute.dsde.workbench", name = "workbench-util_2.12")
  val excludeWorkbenchUtil2 = ExclusionRule(organization = "org.broadinstitute.dsde.workbench", name = "workbench-util2_2.12")
  val excludeWorkbenchModel = ExclusionRule(organization = "org.broadinstitute.dsde.workbench", name = "workbench-model_2.12")
  val excludeWorkbenchMetrics = ExclusionRule(organization = "org.broadinstitute.dsde.workbench", name = "workbench-metrics_2.12")
  val excludeWorkbenchGoogle = ExclusionRule(organization = "org.broadinstitute.dsde.workbench", name = "workbench-google_2.12")
  val excludeGoogleCloudResourceManager = ExclusionRule(organization = "com.google.apis", name = "google-api-services-cloudresourcemanager")
  val excludeGoogleServiceUsage = ExclusionRule(organization = "com.google.apis", name = "google-api-services-serviceusage")
  val excludeSLF4J = ExclusionRule(organization = "org.slf4j")
  val excludeJerseyCore = ExclusionRule(organization = "org.glassfish.jersey.core", name = "*")
  val excludeJerseyMedia = ExclusionRule(organization = "org.glassfish.jersey.media", name = "*")
  val excludeAwsSdk = ExclusionRule(organization = "software.amazon.awssdk", name = "*")

  val sentry: ModuleID = "io.sentry" % "sentry" % sentryVersion
  val sentryLogback: ModuleID = "io.sentry" % "sentry-logback" % sentryVersion

  val jacksonAnnotations: ModuleID = "com.fasterxml.jackson.core" % "jackson-annotations" % jacksonAnnotationsV
  val jacksonDatabind: ModuleID = "com.fasterxml.jackson.core" % "jackson-databind" % jacksonV
  val jacksonCore: ModuleID = "com.fasterxml.jackson.core" % "jackson-core" % jacksonV

  val logstashLogback: ModuleID = "net.logstash.logback" % "logstash-logback-encoder" % "9.0"
  val logbackClassic: ModuleID = "ch.qos.logback" % "logback-classic" % "1.6.8" // CVE-2026-19880: fixed in 1.6.3; no 1.5.x release is fixed

  val ravenLogback: ModuleID = "com.getsentry.raven" % "raven-logback" % "7.8.6"
  val scalaLogging: ModuleID = "com.typesafe.scala-logging" %% "scala-logging" % scalaLoggingV
  val ficus: ModuleID = "com.iheart" %% "ficus" % "1.5.2"
//  val stackdriverLogging: ModuleID = "org.springframework.cloud" % "spring-cloud-gcp-logging" % "1.2.8.RELEASE" excludeAll(excludeSpring, excludeSpringBoot)
  val stackdriverLogging: ModuleID = "com.google.cloud" % "google-cloud-logging-logback" % "0.127.11-alpha"
  val janino: ModuleID = "org.codehaus.janino" % "janino" % "3.1.12" // For if-else logic in logging config

  val akkaActor: ModuleID = "com.typesafe.akka" %% "akka-actor" % akkaV
  val akkaSlf4j: ModuleID = "com.typesafe.akka" %% "akka-slf4j" % akkaV
  val akkaStream: ModuleID = "com.typesafe.akka" %% "akka-stream" % akkaV excludeAll excludeAkkaProtobufV3
  val akkaHttp: ModuleID = "com.typesafe.akka" %% "akka-http" % akkaHttpV excludeAll excludeAkkaActor
  val akkaHttpSprayJson: ModuleID = "com.typesafe.akka" %% "akka-http-spray-json" % akkaHttpV
  val akkaTestKit: ModuleID = "com.typesafe.akka" %% "akka-testkit" % akkaV % "test"
  val akkaHttpTestKit: ModuleID = "com.typesafe.akka" %% "akka-http-testkit" % akkaHttpV % "test"
  val scalaCheck: ModuleID = "org.scalacheck" %% "scalacheck" % scalaCheckV % "test"

  val reactorNetty: ModuleID = "io.projectreactor.netty" % "reactor-netty" % "1.2.18"

  val excludIoGrpc = ExclusionRule(organization = "io.grpc", name = "grpc-core")
  val ioGrpc: ModuleID = "io.grpc" % "grpc-core" % "1.86.0"

  val googleOAuth2: ModuleID = "com.google.auth" % "google-auth-library-oauth2-http" % "0.18.0" excludeAll excludIoGrpc
  val googleStorage: ModuleID = "com.google.apis" % "google-api-services-storage" % "v1-rev20250925-2.0.0" excludeAll excludIoGrpc // force this version

  val monocle: ModuleID = "com.github.julien-truffaut" %% "monocle-core" % monocleVersion
  val monocleMacro: ModuleID = "com.github.julien-truffaut" %% "monocle-macro" % monocleVersion

  val scalaTest: ModuleID = "org.scalatest" %% "scalatest" % scalaTestV % "test"
  val scalaTestScalaCheck = "org.scalatestplus" %% "scalacheck-1-18" % s"${scalaTestV}.0" % Test
  val mockitoScalaTest = "org.mockito" %% "mockito-scala-scalatest" % "2.2.4" % Test

  // All of workbench-libs pull in Akka; exclude it since we provide our own Akka dependency.
  // workbench-google pulls in workbench-{util, model, metrics}; exclude them so we can control the library versions individually.
  val workbenchUtil: ModuleID = "org.broadinstitute.dsde.workbench" %% "workbench-util" % workbenchUtilV excludeAll excludeWorkbenchModel
  val workbenchUtil2: ModuleID = "org.broadinstitute.dsde.workbench" %% "workbench-util2" % workbenchUtil2V excludeAll excludeWorkbenchModel
  val workbenchModel: ModuleID = "org.broadinstitute.dsde.workbench" %% "workbench-model" % workbenchModelV
  val workbenchGoogle: ModuleID =
    "org.broadinstitute.dsde.workbench" %% "workbench-google" % workbenchGoogleV excludeAll (excludeWorkbenchModel, excludeWorkbenchUtil)
  val workbenchOauth2: ModuleID = "org.broadinstitute.dsde.workbench" %% "workbench-oauth2" % workbenchOauth2V
  val workbenchOauth2Tests: ModuleID = "org.broadinstitute.dsde.workbench" %% "workbench-oauth2" % workbenchOauth2V % "test" classifier "tests"
  // the name of the auto-value package changed from auto-value to auto-value-annotations so old libraries are not evicted
  // leading to merge errors during sbt assembly. At this time the old version of auto-value is pulled in through the google2
  // workbench-libs dependency so exclude auto-value from there
  val excludeGoogleAutoValue = ExclusionRule(organization = "com.google.auto.value", name = "auto-value")
  val excludeBouncyCastle = ExclusionRule("org.bouncycastle")
  val workbenchGoogle2: ModuleID =
    "org.broadinstitute.dsde.workbench" %% "workbench-google2" % workbenchGoogle2V excludeAll (
      excludeWorkbenchModel,
      excludeWorkbenchUtil,
      excludeGoogleAutoValue,
      excludeBouncyCastle
    )
  val workbenchNotifications: ModuleID =
    "org.broadinstitute.dsde.workbench" %% "workbench-notifications" % workbenchNotificationsV excludeAll (excludeWorkbenchGoogle, excludeWorkbenchModel)
  val workbenchGoogleTests: ModuleID =
    "org.broadinstitute.dsde.workbench" %% "workbench-google" % workbenchGoogleV % "test" classifier "tests" excludeAll (
      excludeWorkbenchUtil,
      excludeWorkbenchModel
    )
  val workbenchGoogle2Tests: ModuleID =
    "org.broadinstitute.dsde.workbench" %% "workbench-google2" % workbenchGoogle2V % "test" classifier "tests" excludeAll (
      excludeWorkbenchUtil,
      excludeWorkbenchModel
    )
  val googleStorageLocal: ModuleID =
    "com.google.cloud" % "google-cloud-nio" % "0.128.14" % "test" // needed for mocking google cloud storage. Should use same version as wb-libs

  val liquibaseCore: ModuleID = "org.liquibase" % "liquibase-core" % "4.33.0"

  val circeYAML: ModuleID = "io.circe" %% "circe-yaml" % "0.16.1"
  val snakeYAML: ModuleID = "org.yaml" % "snakeyaml" % "2.5"

  val scalikeCore = "org.scalikejdbc" %% "scalikejdbc" % scalikejdbcVersion
  val scalikeCoreConfig = "org.scalikejdbc" %% "scalikejdbc-config" % scalikejdbcVersion
  val scalikeCoreTest = "org.scalikejdbc" %% "scalikejdbc-test" % scalikejdbcVersion % "test"
  val postgres = "org.postgresql" % "postgresql" % postgresDriverVersion

  val slf4jApi: ModuleID = "org.slf4j" % "slf4j-api" % slf4jVersion
  val slf4jSimple: ModuleID = "org.slf4j" % "slf4j-simple" % slf4jVersion

  val okio: ModuleID = "com.squareup.okio" % "okio" % "3.18.2" excludeAll excludeWorkbenchUtil2

  // pact deps
  val pact4sV = "0.9.0"
  val pact4sScalaTest = "io.github.jbwheatley" %% "pact4s-scalatest" % pact4sV % Test
  val pact4sCirce = "io.github.jbwheatley" %% "pact4s-circe" % pact4sV
  val circeCore = "io.circe" %% "circe-core" % "0.14.4"

  val pact4sDependencies = Seq(
    pact4sScalaTest,
    pact4sCirce,
    circeCore,
    slf4jApi,
    slf4jSimple
  )

  val cloudResourceLib: ModuleID =
    "bio.terra" % "terra-cloud-resource-lib" % crlVersion excludeAll (
      excludeGoogleServiceUsage,
      excludeGoogleCloudResourceManager,
      excludeJerseyCore,
      excludeJerseyMedia,
      excludeSLF4J,
      excludeAwsSdk
    )
  val azureManagedApplications: ModuleID =
    "com.azure.resourcemanager" % "azure-resourcemanager-managedapplications" % "1.0.0"

  def excludeSpringBoot = ExclusionRule("org.springframework.boot")
  def excludeSpringAop = ExclusionRule("org.springframework.spring-aop")
  def excludeSpringData = ExclusionRule("org.springframework.data")
  def excludeSpringFramework = ExclusionRule("org.springframework")
  def excludeOpenCensus = ExclusionRule("io.opencensus")
  def excludeGoogleFindBugs = ExclusionRule("com.google.code.findbugs")
  def excludeBroadWorkbench = ExclusionRule("org.broadinstitute.dsde.workbench")
  def excludeSlf4j = ExclusionRule("org.slf4j")
  def excludePostgresql = ExclusionRule("org.postgresql", "postgresql")
  def excludeSnakeyaml = ExclusionRule("org.yaml", "snakeyaml")
  def excludeLiquibase = ExclusionRule("org.liquibase")
  def excludeKubernetes = ExclusionRule("io.kubernetes", "client-java")
  // Sam does not use Stairway; TCL tries to pull in stairway-gcp (compile) and stairway-azure (runtime), and both bring core stairway
  def excludeStairway = ExclusionRule("bio.terra", "stairway")
  def excludeStairwayGcp = ExclusionRule("bio.terra", "stairway-gcp")
  def excludeStairwayAzure = ExclusionRule("bio.terra", "stairway-azure")
  def tclExclusions(m: ModuleID): ModuleID = m.excludeAll(
    excludeSpringBoot,
    excludeSpringAop,
    excludeSpringData,
    excludeSpringFramework,
    excludeOpenCensus,
    excludeGoogleFindBugs,
    excludeBroadWorkbench,
    excludePostgresql,
    excludeSnakeyaml,
    excludeSlf4j,
    excludeLiquibase,
    excludeKubernetes,
    excludeStairway,
    excludeStairwayGcp,
    excludeStairwayAzure
  )

  val terraCommonLib = tclExclusions("bio.terra" % "terra-common-lib" % tclVersion classifier "plain")

  // was included transitively before, now explicit
  val commonsCodec: ModuleID = "commons-codec" % "commons-codec" % "1.23.0"

  val rootDependencies = Seq(
    // proactively pull in latest versions of Jackson libs, instead of relying on the versions
    // specified as transitive dependencies, due to OWASP DependencyCheck warnings for earlier versions.
    ioGrpc,
    logbackClassic,
    logstashLogback,
    ravenLogback,
    scalaLogging,
    ficus,
    stackdriverLogging,
    janino,
    akkaActor,
    akkaSlf4j,
    akkaStream,
    akkaHttp,
    akkaHttpSprayJson,
    akkaTestKit,
    akkaHttpTestKit,
    googleOAuth2,
    googleStorage,
    monocle,
    monocleMacro,
    scalaTest,
    scalaTestScalaCheck,
    scalaCheck,
    mockitoScalaTest,
    workbenchUtil,
    workbenchModel,
    workbenchGoogle,
    workbenchGoogle2,
    workbenchNotifications,
    workbenchGoogleTests,
    workbenchGoogle2Tests,
    googleStorageLocal,
    workbenchOauth2,
    workbenchOauth2Tests,
    commonsCodec,
    liquibaseCore,
    circeYAML,
    snakeYAML,
    scalikeCore,
    scalikeCoreConfig,
    scalikeCoreTest,
    postgres,
    cloudResourceLib,
    reactorNetty,
    azureManagedApplications,
    sentry,
    sentryLogback,
    okio,
    terraCommonLib
  )

  // Needed because it looks like the dependency overrides of wb-libs doesn't propagate to the importing project...
  val rootDependencyOverrides = Seq(
    "org.apache.commons" % "commons-compress" % "1.28.0",
    "org.apache.commons" % "commons-lang3" % "3.22.0",
    "com.google.guava" % "guava" % "33.8.0-jre", // Force JRE version, not Android version from grpc-core
    // Jackson 2 and Jackson 3 co-exist. Set versions for both:
    "tools.jackson.core" % "jackson-core" % "3.2.4",
    "tools.jackson.core" % "jackson-databind" % "3.2.4",
    jacksonCore,
    jacksonAnnotations,
    jacksonDatabind,
    "com.fasterxml.jackson.datatype" % "jackson-datatype-jdk8" % jacksonV,
    "com.fasterxml.jackson.datatype" % "jackson-datatype-jsr310" % jacksonV,
    // override bouncycastle to address CVE-2026-5598 (requires >= 1.84)
    "org.bouncycastle" % "bcprov-jdk18on" % "1.87",
    "org.bouncycastle" % "bcpkix-jdk18on" % "1.87",
    "org.bouncycastle" % "bcutil-jdk18on" % "1.87",

    // transitive from terra-cloud-resource-library, upgrading to a janitor version available
    // in libs-snapshot-standard
    "bio.terra" % "terra-resource-janitor-client" % "0.113.57-SNAPSHOT",

    // force all transitive netty modules to a single, current version
    "io.netty" % "netty-buffer" % nettyV,
    "io.netty" % "netty-codec" % nettyV,
    "io.netty" % "netty-codec-dns" % nettyV,
    "io.netty" % "netty-codec-http" % nettyV,
    "io.netty" % "netty-codec-http2" % nettyV,
    "io.netty" % "netty-codec-socks" % nettyV,
    "io.netty" % "netty-common" % nettyV,
    "io.netty" % "netty-handler" % nettyV,
    "io.netty" % "netty-handler-proxy" % nettyV,
    "io.netty" % "netty-resolver" % nettyV,
    "io.netty" % "netty-resolver-dns" % nettyV,
    "io.netty" % "netty-resolver-dns-classes-macos" % nettyV,
    "io.netty" % "netty-resolver-dns-native-macos" % nettyV,
    "io.netty" % "netty-transport" % nettyV,
    "io.netty" % "netty-transport-classes-epoll" % nettyV,
    "io.netty" % "netty-transport-classes-kqueue" % nettyV,
    "io.netty" % "netty-transport-native-epoll" % nettyV,
    "io.netty" % "netty-transport-native-kqueue" % nettyV,
    "io.netty" % "netty-transport-native-unix-common" % nettyV
  )
}
