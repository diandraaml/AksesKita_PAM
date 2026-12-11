package com.example.akseskita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.akseskita.model.*
import com.example.akseskita.repository.CommunityRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CommunityState(val rows: List<CommunityOverview> = emptyList(), val detail: CommunityOverview? = null, val loading: Boolean = false, val error: String? = null, val more: Boolean = true)
class CommunityViewModel : ViewModel() {
    private val repo = CommunityRepository()
    private val _state = MutableStateFlow(CommunityState())
    val state = _state.asStateFlow()
    private var query = CommunityQuery()
    private var job: Job? = null
    fun uid() = runCatching { repo.uid() }.getOrNull()
    fun list(q: CommunityQuery, append: Boolean = false) {
        if (append && (_state.value.loading || !_state.value.more)) return
        job?.cancel(); query = q
        val old = if (append) _state.value.rows else emptyList()
        _state.value = CommunityState(rows=old,loading=true)
        job = viewModelScope.launch {
            try { if(!append) delay(250); val rows = repo.list(q, old.size); _state.value = CommunityState(rows=(old+rows).distinctBy { it.id }, more=rows.size==10) }
            catch(e: CancellationException) { throw e } catch(e: Exception) { _state.update { it.copy(loading=false,error=e.message ?: "Gagal memuat komunitas") } }
        }
    }
    fun more() = list(query,true)
    fun detail(id: String) { job?.cancel(); job = viewModelScope.launch { perform { _state.update { it.copy(detail=repo.detail(id)) } } } }
    private suspend fun perform(block: suspend () -> Unit) {
        _state.update { it.copy(loading=true,error=null) }
        try { block() } catch(e: CancellationException) { throw e } catch(e: Exception) { _state.update { it.copy(error=e.message ?: "Operasi gagal") } } finally { _state.update { it.copy(loading=false) } }
    }
    fun save(id: String?, name: String, desc: String, cat: String, done: (String)->Unit) {
        if(_state.value.loading) return
        if(name.trim().length !in 3..80 || desc.trim().length !in 1..500 || cat !in communityCategories) { _state.update { it.copy(error="Nama 3–80 karakter, deskripsi 1–500 karakter, dan kategori wajib.") }; return }
        viewModelScope.launch { perform { val result = if(id==null) repo.create(name.trim(),desc.trim(),cat) else { repo.edit(id,name.trim(),desc.trim(),cat); id }; done(result) } }
    }
    fun join(id: String, done: ()->Unit) { if(!_state.value.loading) viewModelScope.launch { perform { repo.join(id); done() } } }
    fun leave(id: String, done: ()->Unit) { if(!_state.value.loading) viewModelScope.launch { perform { repo.leave(id); done() } } }
}
