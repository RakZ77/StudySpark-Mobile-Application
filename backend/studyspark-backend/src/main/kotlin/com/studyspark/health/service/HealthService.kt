
package com.studyspark.health.service

import com.studyspark.health.dto.HealthResponse
import org.springframework.stereotype.Service
import javax.sql.DataSource

@Service
class HealthService(
    private val dataSource: DataSource
) {

    fun checkHealth(): HealthResponse {

        val databaseConnected = try {
            dataSource.connection.use { connection ->
                connection.isValid(2)
            }
        } catch (exception: Exception) {
            false
        }

        return HealthResponse(
            status = if (databaseConnected) "UP" else "DEGRADED",
            application = "StudySpark Backend",
            database = if (databaseConnected) "CONNECTED" else "DISCONNECTED"
        )
    }
}
