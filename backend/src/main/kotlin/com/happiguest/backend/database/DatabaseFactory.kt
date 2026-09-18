package com.happiguest.backend.database

import com.happiguest.backend.config.AppConfig
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import java.sql.Connection

class DatabaseFactory(
    private val config: AppConfig,
) {
    lateinit var dataSource: HikariDataSource
        private set

    fun isConnected(): Boolean = ::dataSource.isInitialized && !dataSource.isClosed

    fun connect() {
        val hikari =
            HikariConfig().apply {
                jdbcUrl = config.databaseUrl
                username = config.databaseUser
                password = config.databasePassword
                maximumPoolSize = 10
                minimumIdle = 1
                connectionTimeout = 5_000
                poolName = "happiguest-pool"
            }
        dataSource = HikariDataSource(hikari)
        Flyway
            .configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .load()
            .migrate()
    }

    fun healthCheck(): Boolean = ::dataSource.isInitialized && dataSource.connection.use { it.isValid(2) }

    fun <T> transaction(block: Connection.() -> T): T =
        dataSource.connection.use { connection ->
            connection.autoCommit = false
            try {
                val result = connection.block()
                connection.commit()
                result
            } catch (error: Throwable) {
                connection.rollback()
                throw error
            }
        }

    fun close() {
        if (::dataSource.isInitialized) dataSource.close()
    }
}
