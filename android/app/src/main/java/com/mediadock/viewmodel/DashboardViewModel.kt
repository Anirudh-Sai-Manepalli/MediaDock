package com.mediadock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.mediadock.data.ApiClient
import com.mediadock.data.ServerRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.ConnectException

class DashboardViewModel : ViewModel() {
    // MVP defaults to the local Termux agent. Configure token and remote Tailscale
    // address before using this outside the phone.
    private var repository = ServerRepository(ApiClient("http://127.0.0.1:8765", "CHANGE_ME"))
    var status: JSONObject? by mutableStateOf(null)
        private set
    var message: String by mutableStateOf("Connect to your Termux agent")
        private set
    var logs: String by mutableStateOf("")
        private set
    var busy: Boolean by mutableStateOf(false)
        private set

    fun configure(url: String, token: String) {
        repository = ServerRepository(ApiClient(url, token))
        refresh()
    }
    fun refresh() = viewModelScope.launch {
        busy = true
        try {
            status = repository.status()
            message = "Connected"
        } catch (e: Exception) {
            message = e.message ?: "Connection failed"
        } finally { busy = false }
    }
    fun action(service: String, action: String) = viewModelScope.launch {
        busy = true
        try {
            repository.action(service, action)
            message = "$service: $action requested"
            status = repository.status()
        } catch (e: Exception) { message = e.message ?: "Action failed" }
        finally { busy = false }
    }
    fun loadLogs() = viewModelScope.launch {
        try { logs = repository.logs().optString("logs", "No logs returned") }
        catch (e: Exception) { logs = e.message ?: "Unable to load logs" }
    }
}
