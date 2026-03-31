package ru.sberbank.pdzcheck

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Главный класс приложения PDZ Check.
 *
 * Приложение предназначено для проверки контрагентов (дебиторов) по базам
 * ЕФРСБ (Единый федеральный реестр сведений о банкротстве) и
 * ЕФРСДЮЛ (Единый федеральный реестр юридически значимых сведений).
 *
 * Основной поток:
 * 1. Пользователь загружает Excel-файл с данными ПДЗ (ИНН, дебитор, ДЗО)
 * 2. Система создаёт лид и парсит записи из файла
 * 3. По каждой записи выполняется поиск сообщений в ЕФРСБ/ЕФРСДЮЛ
 * 4. На основе найденных сообщений проставляются статусы (банкротство, ликвидация, исключение)
 * 5. Пользователь скачивает итоговый Excel-файл с результатами проверки
 */
@SpringBootApplication
class PdzCheckApplication

fun main(args: Array<String>) {
    runApplication<PdzCheckApplication>(*args)
}
