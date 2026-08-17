plugins {
    java
    application
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

dependencies {
    implementation(libs.slf4j.api)
    runtimeOnly(libs.slf4j.simple)
    implementation(libs.spark.sql) {
        exclude(group = "org.apache.logging.log4j", module = "log4j-slf4j2-impl")
    }
    implementation(libs.spark.cobol)
}

application {
    mainClass.set("dgroomes.App")
    // Spark 4 on JDK 17+ needs the add-opens. native-access quiets Hadoop on JDK 24+.
    applicationDefaultJvmArgs = listOf(
        "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
        "--add-opens=java.base/java.nio=ALL-UNNAMED",
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "--enable-native-access=ALL-UNNAMED"
    )
}
