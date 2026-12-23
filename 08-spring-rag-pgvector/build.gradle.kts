plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.uce.edu"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

extra["springAiVersion"] = "2.1.0-M1"

dependencies {
    implementation("org.springframework.ai:spring-ai-starter-model-openai")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    //--readers
    implementation("org.springframework.ai:spring-ai-pdf-document-reader")
    implementation("org.springframework.ai:spring-ai-tika-document-reader")

    //--embeddings
    implementation("org.springframework.ai:spring-ai-starter-model-transformers")

    //--pgvector
    implementation("org.springframework.ai:spring-ai-starter-vector-store-pgvector")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.postgresql:postgresql")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
    }
}

tasks.register<JavaExec>("runLoad") {
    group = "application"
    description = "Ejecuta el pipeline de carga de documentos a PGVector"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.programacion.taller3.VectorStoreMain")
}

tasks.register<JavaExec>("runSearch") {
    group = "application"
    description = "Ejecuta el pipeline de consulta vectorial en PGVector"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.programacion.taller3.VectorStoreSearchMain")
}
