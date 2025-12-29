package com.qeepl.migration

import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import io.mongock.api.annotations.ChangeUnit
import io.mongock.api.annotations.Execution
import io.mongock.api.annotations.RollbackExecution

/**
 * Example migration template
 * Copy this file and modify to create new migrations
 *
 * ВАЖНО:
 * - Каждая миграция должна иметь уникальный id
 * - order определяет порядок выполнения (используйте 001, 002, 003 и т.д.)
 * - Всегда указывайте author
 */
@ChangeUnit(id = "002-example-migration", order = "002", author = "payment-service")
class DatabaseChangeLog002_Example {

    /**
     * Этот метод выполняется при запуске миграции
     *
     * Примеры операций:
     *
     * 1. Создание новой коллекции:
     *    mongoDatabase.createCollection("new_collection")
     *
     * 2. Создание индекса:
     *    val collection = mongoDatabase.getCollection("collection_name")
     *    collection.createIndex(
     *        Indexes.ascending("field_name"),
     *        IndexOptions().unique(true).name("idx_field_name")
     *    )
     *
     * 3. Создание составного индекса:
     *    collection.createIndex(
     *        Indexes.compoundIndex(
     *            Indexes.ascending("field1"),
     *            Indexes.descending("field2")
     *        ),
     *        IndexOptions().name("idx_field1_field2")
     *    )
     *
     * 4. Обновление документов:
     *    val collection = mongoDatabase.getCollection("collection_name")
     *    collection.updateMany(
     *        Filters.exists("oldField"),
     *        Updates.rename("oldField", "newField")
     *    )
     *
     * 5. Добавление нового поля с значением по умолчанию:
     *    collection.updateMany(
     *        Filters.exists("newField", false),
     *        Updates.set("newField", "defaultValue")
     *    )
     */
    @Execution
    fun executeExample(mongoDatabase: MongoDatabase) {
        // Пример: добавление нового индекса в существующую коллекцию
        val bookingsCollection = mongoDatabase.getCollection("bookings")

        // Создаем текстовый индекс для поиска по описанию
        bookingsCollection.createIndex(
            Indexes.text("description"),
            IndexOptions().name("idx_booking_description_text")
        )
    }

    /**
     * Откат миграции (опционально)
     * Этот метод будет вызван при откате миграции
     */
    @RollbackExecution
    fun rollbackExample(mongoDatabase: MongoDatabase) {
        val bookingsCollection = mongoDatabase.getCollection("bookings")
        // Удаляем созданный индекс
        bookingsCollection.dropIndex("idx_booking_description_text")
    }
}
