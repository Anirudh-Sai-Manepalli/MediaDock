package com.mediadock.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ServerRepository(
    private val api: ApiClient
) {
    suspend fun status(): JSONObject = withContext(Dispatchers.IO) { api.get("/v1/status") }
    suspend fun action(service: String, action: String): JSONObject =
        withContext(Dispatchers.IO) { api.post("/v1/action", JSONObject()
            .put("service", service).put("action", action)) }
    suspend fun logs(): JSONObject = withContext(Dispatchers.IO) { api.get("/v1/logs") }
}
