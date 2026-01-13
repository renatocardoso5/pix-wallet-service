import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
	java
	id("org.springframework.boot") version "3.3.3"
	id("io.spring.dependency-management") version "1.1.3"
	kotlin("jvm") version "1.9.24"
	kotlin("plugin.spring") version "1.9.24"
	id("org.liquibase.gradle") version "2.2.0"
}

group = "org.com.br"
version = "0.0.1-SNAPSHOT"
java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(21))
	}
}
configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}
configurations.all {
	exclude(group = "org.hibernate", module = "hibernate-envers")
}
repositories {
	mavenCentral()
	maven { url = uri("https://repo1.maven.org/maven2/") }
	maven { url = uri("https://maven.repository.redhat.com/ga/") }
	maven { url = uri("https://repo.spring.io/milestone") }
	maven { url = uri("https://repo.spring.io/snapshot") }
}
extra["springCloudVersion"] = "2023.0.3"
extra["springdocVersion"] = "2.1.0"
extra["servletApiVersion"] = "4.0.1"
extra["keycloakVersion"] = "25.0.3"
extra["liquibaseCoreVersion"] = "4.23.0"
extra["liquibaseHibernateVersion"] = "4.23.0"
extra["hibernateCoreVersion"] = "6.2.7.Final"
extra["hibernateEnversVersion"] = "6.2.7.Final"
extra["jakartaServletApiVersion"] = "5.0.0"
extra["resilience4jVersion"] = "2.0.2"
extra["resilience4jSpringBoot3Version"] = "2.0.2"
extra["jacksonDatabindVersion"] = "2.15.2"
extra["jacksonVersion"] = "2.15.2"
extra["hibernateTypesVersion"] = "2.21.1"
extra["postgresqlVersion"] = "42.7.2"
extra["javaDotenvVersion"] = "5.2.2"

dependencies {
	// Spring Boot
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-aop")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-webflux")
	implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
	implementation("org.springframework.boot:spring-boot-starter-oauth2-client")

	// Kotlin
	implementation(kotlin("stdlib"))

	// Segurança (Keycloak)
	implementation("org.keycloak:keycloak-spring-boot-starter:${property("keycloakVersion")}")

	// Persistência e Banco de Dados
	implementation("org.postgresql:postgresql:${property("postgresqlVersion")}")
	implementation("com.vladmihalcea:hibernate-types-60:${property("hibernateTypesVersion")}")
	implementation("org.hibernate.orm:hibernate-core:${property("hibernateCoreVersion")}")
	implementation("org.hibernate.orm:hibernate-envers:${property("hibernateEnversVersion")}")

	// Liquibase
	implementation("org.liquibase:liquibase-core:${property("liquibaseCoreVersion")}")
	liquibaseRuntime("org.liquibase.ext:liquibase-hibernate6:${property("liquibaseHibernateVersion")}")
	liquibaseRuntime("org.liquibase:liquibase-core:${property("liquibaseCoreVersion")}")
	liquibaseRuntime("info.picocli:picocli:4.6.1")
	liquibaseRuntime("com.h2database:h2")

	// OpenAPI (Documentação)
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${property("springdocVersion")}")

	// Segurança Adicional (Jackson, Jakarta)
	implementation("jakarta.servlet:jakarta.servlet-api:${property("jakartaServletApiVersion")}")
	implementation("com.fasterxml.jackson.core:jackson-databind:${property("jacksonDatabindVersion")}")
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${property("jacksonVersion")}")

	// Resilience4j (Tolerância a Falhas)
	implementation("io.github.resilience4j:resilience4j-spring-boot3:${property("resilience4jSpringBoot3Version")}")
	implementation("io.github.resilience4j:resilience4j-circuitbreaker")
	implementation("io.github.resilience4j:resilience4j-retry")
	implementation("io.github.resilience4j:resilience4j-ratelimiter")
	implementation("io.github.resilience4j:resilience4j-bulkhead")
	implementation("io.github.resilience4j:resilience4j-timelimiter")

	// Spring Cloud (Configuração e Circuit Breaker)
	implementation("org.springframework.cloud:spring-cloud-starter-circuitbreaker-resilience4j")
	implementation("org.springframework.cloud:spring-cloud-starter-config")

	// Observabilidade (Zipkin)
	implementation("io.zipkin.reporter2:zipkin-reporter-brave")

	// Dotenv (Variáveis de Ambiente)
	implementation("io.github.cdimascio:java-dotenv:${property("javaDotenvVersion")}")

	// Lombok
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	// Testes
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}


dependencyManagement {
	imports {
		mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
	jvmArgs = listOf(
		"--add-opens=java.base/jdk.internal.loader=ALL-UNNAMED",
		"--add-opens=java.base/java.lang=ALL-UNNAMED",
		"--add-opens=java.base/java.util=ALL-UNNAMED"
	)
	testLogging {
		events("passed", "skipped", "failed")
		exceptionFormat = TestExceptionFormat.FULL
	}
}

tasks.register<JavaExec>("startH2Server") {
	group = "database"
	description = "Starts the H2 database server"
	classpath = sourceSets["main"].runtimeClasspath
	mainClass.set("org.h2.tools.Server")
	args = listOf(
		"-tcp", "-tcpAllowOthers", "-tcpPort", "9092",
		"-web", "-webAllowOthers", "-webPort", "8082",
		"-ifNotExists", // This flag ensures the database is created if it does not exist
		"-baseDir", "./data/h2"
	)
}