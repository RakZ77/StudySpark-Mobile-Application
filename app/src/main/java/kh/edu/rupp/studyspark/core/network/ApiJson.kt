package kh.edu.rupp.studyspark.core.network

import kotlinx.serialization.json.Json

/** One JSON configuration used for requests, responses and error bodies. */
val apiJson = Json {
    ignoreUnknownKeys = true   // the backend can add fields without breaking the app
    explicitNulls = false
}