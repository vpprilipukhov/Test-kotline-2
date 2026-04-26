package ru.sberbank.pcp

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Главный класс приложения PCP (модуль ПРПА / ЦУЗ / ПСИП).
 *
 * Назначение:
 *   - принимать пользовательскую форму создания записи (этап 1)
 *   - находить лидера и создавать задачу для него (номинально)
 *   - принимать форму лидера с тремя дополнительными полями (этап 2)
 *   - возвращать запись по id
 *
 * Архитектура:
 *   - Jimmer ORM (KSqlClient)
 *   - Spring Boot 3 / Kotlin 1.9
 *   - H2 (file-based) для локального запуска
 */
@SpringBootApplication
class PcpApplication

fun main(args: Array<String>) {
    runApplication<PcpApplication>(*args)
}
