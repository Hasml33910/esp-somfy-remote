package com.christophe.espsomfyrts.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.christophe.espsomfyrts.data.SettingsRepository
import com.christophe.espsomfyrts.model.Group
import com.christophe.espsomfyrts.model.Shade
import com.christophe.espsomfyrts.network.ApiClient
import com.christophe.espsomfyrts.network.ESPSomfyApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ConnectionState {
    data object Unconfigured : ConnectionState()
    data object Connecting : ConnectionState()
    data object Connected : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

private const val POLL_INTERVAL_MS = 4000L

class ShadesViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    private var api: ESPSomfyApi? = null
    private var pollingJob: Job? = null

    private val _host = MutableStateFlow("")
    val host: StateFlow<String> = _host.asStateFlow()

    private val _port = MutableStateFlow(SettingsRepository.DEFAULT_PORT)
    val port: StateFlow<String> = _port.asStateFlow()

    private val _shades = MutableStateFlow<List<Shade>>(emptyList())
    val shades: StateFlow<List<Shade>> = _shades.asStateFlow()

    private val _groups = MutableStateFlow<List<Group>>(emptyList())
    val groups: StateFlow<List<Group>> = _groups.asStateFlow()

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Unconfigured)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedHost = settingsRepository.getHost()
            val savedPort = settingsRepository.getPort()
            _host.value = savedHost
            _port.value = savedPort
            if (savedHost.isNotBlank()) {
                connect(savedHost, savedPort)
            }
        }
    }

    fun connect(host: String, port: String) {
        _host.value = host
        _port.value = port
        api = ApiClient.create(host, port)
        _connectionState.value = ConnectionState.Connecting

        viewModelScope.launch {
            settingsRepository.save(host, port)
        }

        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                refresh()
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private suspend fun refresh() {
        val currentApi = api ?: return
        try {
            val shadeList = currentApi.getShades()
            val groupList = currentApi.getGroups()
            _shades.value = shadeList
            _groups.value = groupList
            _connectionState.value = ConnectionState.Connected
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(describeError(e))
        }
    }

    fun sendShadeCommand(shadeId: Int, command: String) {
        val currentApi = api ?: return
        viewModelScope.launch {
            try {
                val updated = currentApi.sendShadeCommand(shadeId, command)
                updateShadeInList(updated)
            } catch (e: Exception) {
                _connectionState.value = ConnectionState.Error(describeError(e))
            }
        }
    }

    fun setShadeTarget(shadeId: Int, target: Int) {
        val currentApi = api ?: return
        viewModelScope.launch {
            try {
                val updated = currentApi.setShadeTarget(shadeId, target)
                updateShadeInList(updated)
            } catch (e: Exception) {
                _connectionState.value = ConnectionState.Error(describeError(e))
            }
        }
    }

    fun sendGroupCommand(groupId: Int, command: String) {
        val currentApi = api ?: return
        viewModelScope.launch {
            try {
                currentApi.sendGroupCommand(groupId, command)
                refresh()
            } catch (e: Exception) {
                _connectionState.value = ConnectionState.Error(describeError(e))
            }
        }
    }

    private fun updateShadeInList(updated: Shade) {
        _shades.value = _shades.value.map { if (it.shadeId == updated.shadeId) updated else it }
    }

    private fun describeError(e: Exception): String = e.message ?: e.toString()

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}
