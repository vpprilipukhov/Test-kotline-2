package ru.sberbank.pdzcheck.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * Конфигурация CORS (Cross-Origin Resource Sharing).
 *
 * Разрешает фронтенду (React, порт 5173 — стандартный порт Vite)
 * обращаться к API бэкенда (порт 8080).
 * Без этой конфигурации браузер блокировал бы запросы из-за разных портов.
 */
@Configuration
class CorsConfig {

    @Bean
    fun corsConfigurer(): WebMvcConfigurer {
        return object : WebMvcConfigurer {
            override fun addCorsMappings(registry: CorsRegistry) {
                registry.addMapping("/api/**")           // Разрешаем CORS для всех API-эндпоинтов
                    .allowedOrigins("http://localhost:5173") // Адрес фронтенда (Vite dev server)
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true)
            }
        }
    }
}
