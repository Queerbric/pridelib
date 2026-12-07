import dev.lambdaurora.mcdev.task.ConvertAccessWidenerToTransformer

plugins {
	id("pride")
	alias(libs.plugins.loom)
	alias(libs.plugins.lambdamcdev)
	`java-library`
	`maven-publish`
}

base.archivesName.set("pridelib")

// This field defines the Java version your mod target.
val targetJavaVersion = Integer.parseInt(project.property("java_version") as String)

java {
	sourceCompatibility = JavaVersion.toVersion(targetJavaVersion)
	targetCompatibility = JavaVersion.toVersion(targetJavaVersion)

	withSourcesJar()
}

val neoforgeSourceSet = sourceSets.create("neoforge") {
	this.compileClasspath += sourceSets.main.get().compileClasspath
	this.runtimeClasspath += sourceSets.main.get().runtimeClasspath
}

val testmodSourceSet = sourceSets.create("testmod") {
	this.compileClasspath += sourceSets.main.get().compileClasspath
	this.runtimeClasspath += sourceSets.main.get().runtimeClasspath
}

loom {
	runtimeOnlyLog4j = true
	accessWidenerPath = file("src/main/resources/pride.accesswidener")

	runs {
		register("testmodClient") {
			client()
			sourceSet = "testmod"
		}
	}
}

repositories {
	maven {
		name = "Gegy"
		url = uri("https://maven.gegy.dev/releases/")
	}
	maven {
		name = "ParchmentMC"
		url = uri("https://maven.parchmentmc.org")
	}
	maven {
		name = "NeoForge"
		url = uri("https://maven.neoforged.net/releases/")
		content {
			includeGroupByRegex("net\\.neoforged.*")
			includeGroupByRegex("cpw\\.mods.*")
		}
	}
	mavenLocal()
}

dependencies {
	minecraft(libs.minecraft)
	implementation(libs.fabric.loader)

	implementation(libs.yumi.mc.foundation)
	implementation(fabricApi.module("fabric-resource-loader-v1", project.property("fabric_api_version") as String))

	"neoforgeCompileOnly"(libs.neoforge.loader)
	"neoforgeCompileOnly"(variantOf(libs.neoforge.api) { classifier("universal") })
	"neoforgeImplementation"(sourceSets.main.get().output)

	"testmodImplementation"(sourceSets.main.get().output)
}

tasks.withType<JavaCompile>().configureEach {
	options.encoding = "UTF-8"
	options.release.set(targetJavaVersion)
}

tasks.processResources {
	inputs.property("version", project.version)

	filesMatching("fabric.mod.json") {
		expand("version" to (inputs.properties["version"] as String))
	}
}

tasks.getByName("processNeoforgeResources") {
	this as ProcessResources
	inputs.property("version", project.version)

	filesMatching("META-INF/neoforge.mods.toml") {
		expand("version" to (inputs.properties["version"] as String))
	}
}

val convertAWtoATTask = tasks.register("convertAWtoAT", ConvertAccessWidenerToTransformer::class) {
	this.group = "generation"
	this.input = project.file("src/main/resources/pride.accesswidener")
	this.output = project.layout.buildDirectory.get().file("generated/accesstransformer.cfg")
}

tasks.jar {
	dependsOn(convertAWtoATTask)

	inputs.property("archivesName", base.archivesName)

	from("LICENSE") {
		rename { "${it}_${inputs.properties["archivesName"]}" }
	}
	from(neoforgeSourceSet.output)
	from(convertAWtoATTask) {
		into("META-INF")
	}
}

tasks.getByName("sourcesJar", Jar::class) {
	from(neoforgeSourceSet.java.sourceDirectories)
	from(neoforgeSourceSet.resources.sourceDirectories)
	from(convertAWtoATTask) {
		into("META-INF")
	}
}

// configure the maven publication
publishing {
	publications {
		create<MavenPublication>("maven") {
			from(components["java"])

			pom {
				name = "Pride Lib"
				description = "A unified library for data-driven flags"
			}
		}
	}

	repositories {
		mavenLocal()
		maven {
			name = "BuildDirLocal"
			url = uri("${layout.buildDirectory.get()}/repo")
		}

		val prideLibMaven = System.getenv("PRIDELIB_MAVEN")
		if (prideLibMaven != null) {
			maven {
				name = "PrideLibMaven"
				url = uri(prideLibMaven)
				credentials {
					username = (project.findProperty("gpr.user") ?: System.getenv("MAVEN_USERNAME")) as String
					password = (project.findProperty("gpr.key") ?: System.getenv("MAVEN_PASSWORD")) as String
				}
			}
		}
	}
}
