package com.smishing.detector.ui

import android.app.Application
import androidx.lifecycle.*
import com.smishing.detector.data.AppDatabase
import com.smishing.detector.data.ScannedMessage
import kotlinx.coroutines.launch

enum class FilterMode { ALL, SCAM, SAFE, QUARANTINE }

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).scannedMessageDao()

    private val _filter = MutableLiveData(FilterMode.ALL)
    val filterMode: LiveData<FilterMode> = _filter

    private val _searchQuery = MutableLiveData("")

    // Combined filter + search reactive query
    private val filterAndSearch = MediatorLiveData<Pair<FilterMode, String>>().apply {
        addSource(_filter) { value = Pair(it, _searchQuery.value.orEmpty()) }
        addSource(_searchQuery) { value = Pair(_filter.value ?: FilterMode.ALL, it) }
    }

    val messages: LiveData<List<ScannedMessage>> = filterAndSearch.switchMap { (mode, query) ->
        if (query.isBlank()) {
            when (mode) {
                FilterMode.ALL        -> dao.getAllMessages()
                FilterMode.SCAM       -> dao.getScamMessages()
                FilterMode.SAFE       -> dao.getSafeMessages()
                FilterMode.QUARANTINE -> dao.getQuarantinedMessages()
            }
        } else {
            when (mode) {
                FilterMode.ALL        -> dao.searchMessages(query)
                FilterMode.SCAM       -> dao.searchScamMessages(query)
                FilterMode.SAFE       -> dao.searchSafeMessages(query)
                FilterMode.QUARANTINE -> dao.searchQuarantinedMessages(query)
            }
        }.asLiveData()
    }

    val scamCount:  LiveData<Int> = dao.getScamCount().asLiveData()
    val totalCount: LiveData<Int> = dao.getTotalCount().asLiveData()
    val safeCount:  LiveData<Int> = dao.getSafeCount().asLiveData()
    val quarantinedCount: LiveData<Int> = dao.getQuarantinedCount().asLiveData()

    fun setFilter(mode: FilterMode) { _filter.value = mode }

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun delete(msg: ScannedMessage) = viewModelScope.launch { dao.delete(msg) }

    fun clearAll() = viewModelScope.launch { dao.deleteAll() }

    fun releaseFromQuarantine(id: Int) = viewModelScope.launch {
        dao.updateQuarantine(id, false)
    }
}
