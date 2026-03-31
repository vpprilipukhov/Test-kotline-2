import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("org.springframework.boot") version "3.2.5"
    id("io.spring.dependency-management") version "1.1.4"
    kotlin("jvm") version "1.9.23"
    kotlin("plugin.spring") version "1.9.23"
    // Jimmer использует KSP (Kotlin Symbol Processing) для генерации кода
    id("com.google.devtools.ksp") version "1.9.23-1.0.20"
}

group = "ru.sberbank"
version = "0.0.1-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

// Версия Jimmer ORM — единое место для управления версией
val jimmerVersion = "0.8.147"

dependencies {
    // ===== Spring Boot =====
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")

    // ===== Kotlin =====
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    // ===== Jimmer ORM — основная ORM библиотека =====
    // Jimmer Spring Boot стартер для Kotlin (включает все необходимые зависимости)
    implementation("org.babyfish.jimmer:jimmer-spring-boot-starter:${jimmerVersion}")
    // KSP-процессор для генерации Jimmer-кода (Draft, Fetcher, Table классы)
    ksp("org.babyfish.jimmer:jimmer-ksp:${jimmerVersion}")

    // ===== Apache POI — библиотека для работы с Excel файлами =====
    // poi-ooxml поддерживает формат .xlsx (Office Open XML)
    implementation("org.apache.poi:poi-ooxml:5.2.5")

    // ===== База данных H2 — встроенная БД для простоты запуска =====
    runtimeOnly("com.h2database:h2")

    // ===== Тестирование =====
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs += "-Xjsr305=strict"
        jvmTarget = "17"
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Указываем KSP, где искать сгенерированные исходники
kotlin {
    sourceSets.main {
        kotlin.srcDir("build/generated/ksp/main/kotlin")
    }
}
