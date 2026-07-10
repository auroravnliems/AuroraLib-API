plugins {
    kotlin("jvm") version "2.1.20"
    `java-library`
    `maven-publish`
}

// JitPack re-publishes this under  com.github.<user>:AuroraLib-API:<tag>
// so the groupId below is only used for a local/manual publish.
group = "net.auroracraft"
version = "2.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // Only needed to compile the interface (it references Player/ItemStack).
    // It is NOT bundled — consumers already have a server API on the classpath.
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
}

kotlin {
    jvmToolchain(21)
}

java {
    // ship sources so consumers get inline docs & navigation in the IDE
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            artifactId = "AuroraLib-API"
        }
    }
}
