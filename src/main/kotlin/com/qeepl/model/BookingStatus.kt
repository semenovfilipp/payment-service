package com.qeepl.model

/**
 * Статусы бронирования.
 * Находится в отдельном файле для переиспользования в DTO и других компонентах.
 */
enum class BookingStatus {
    NEW,
    PAID,
    CANCELED
}
