package com.qeepl.migration

import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import io.mongock.api.annotations.ChangeUnit
import io.mongock.api.annotations.Execution
import io.mongock.api.annotations.RollbackExecution

/**
 * Initial migration for payment service
 * Creates collections and indexes for bookings and payments
 *
 * Note: Mongock миграции находятся в src/main/kotlin а не в resources,
 * так как это Kotlin код, а не SQL скрипты. Mongock сканирует указанный пакет
 * и выполняет миграции как обычный Java/Kotlin код с доступом к MongoDatabase API.
 */
@ChangeUnit(id = "001-initial-schema", order = "001", author = "payment-service")
class DatabaseChangeLog001 {

    @Execution
    fun createInitialSchema(mongoDatabase: MongoDatabase) {
        // Create bookings collection
        mongoDatabase.createCollection("bookings")

        val bookingsCollection = mongoDatabase.getCollection("bookings")

        // Create unique index on token field
        bookingsCollection.createIndex(
            Indexes.ascending("token"),
            IndexOptions().unique(true).name("idx_booking_token")
        )

        // Create index on userId for faster queries
        bookingsCollection.createIndex(
            Indexes.ascending("userId"),
            IndexOptions().name("idx_booking_userId")
        )

        // Create index on status for filtering
        bookingsCollection.createIndex(
            Indexes.ascending("status"),
            IndexOptions().name("idx_booking_status")
        )

        // Create compound index on userId and status
        bookingsCollection.createIndex(
            Indexes.compoundIndex(
                Indexes.ascending("userId"),
                Indexes.ascending("status")
            ),
            IndexOptions().name("idx_booking_userId_status")
        )

        // Create index on createdAt for sorting
        bookingsCollection.createIndex(
            Indexes.descending("createdAt"),
            IndexOptions().name("idx_booking_createdAt")
        )

        // Create payments collection
        mongoDatabase.createCollection("payments")

        val paymentsCollection = mongoDatabase.getCollection("payments")

        // Create index on bookingId
        paymentsCollection.createIndex(
            Indexes.ascending("bookingId"),
            IndexOptions().name("idx_payment_bookingId")
        )

        // Create index on status for filtering
        paymentsCollection.createIndex(
            Indexes.ascending("status"),
            IndexOptions().name("idx_payment_status")
        )

        // Create index on providerTransactionId
        paymentsCollection.createIndex(
            Indexes.ascending("providerTransactionId"),
            IndexOptions().name("idx_payment_providerTransactionId")
        )

        // Create compound index on status and updatedAt for scheduler queries
        paymentsCollection.createIndex(
            Indexes.compoundIndex(
                Indexes.ascending("status"),
                Indexes.descending("updatedAt")
            ),
            IndexOptions().name("idx_payment_status_updatedAt")
        )

        // Create index on createdAt for sorting
        paymentsCollection.createIndex(
            Indexes.descending("createdAt"),
            IndexOptions().name("idx_payment_createdAt")
        )
    }

    @RollbackExecution
    fun rollback(mongoDatabase: MongoDatabase) {
        // Drop collections
        mongoDatabase.getCollection("bookings").drop()
        mongoDatabase.getCollection("payments").drop()
    }
}
