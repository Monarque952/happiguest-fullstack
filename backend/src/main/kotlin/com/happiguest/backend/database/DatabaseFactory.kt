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
        dataSource =
            HikariDataSource(
                dataSourceConfig(
                    "happiguest-runtime",
                    config.databaseUser,
                    config.databasePassword,
                    10,
                ),
            )
        val migrationDataSource =
            HikariDataSource(
                dataSourceConfig(
                    "happiguest-migration",
                    config.migrationDatabaseUser,
                    config.migrationDatabasePassword,
                    2,
                ),
            )
        try {
            Flyway
                .configure()
                .dataSource(migrationDataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate()
        } finally {
            migrationDataSource.close()
        }
    }

    private fun dataSourceConfig(
        poolName: String,
        username: String,
        password: String,
        maximumPoolSize: Int,
    ) = HikariConfig().apply {
        jdbcUrl = config.databaseUrl
        this.username = username
        this.password = password
        this.maximumPoolSize = maximumPoolSize
        minimumIdle = 1
        connectionTimeout = 5_000
        this.poolName = poolName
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
