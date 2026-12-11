package com.example.akseskita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.akseskita.model.*
import com.example.akseskita.repository.CommunityRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CommunityChatState(val detail: CommunityOverview?=null, val messages: List<Message> = emptyList(), val names: Map<String,String> = emptyMap(), val error: String?=null, val loading: Boolean=true, val busy: Boolean=false, val more: Boolean=true)
class CommunityChatViewModel: ViewModel() {
    private val repo=CommunityRepository()
    private val _state=MutableStateFlow(CommunityChatState())
    val state=_state.asStateFlow()
    private var job: Job?=null
    private var limit=30
    private val mutex=Mutex()
    fun uid()=runCatching { repo.uid() }.getOrNull()
    fun start(id:String) {
        job?.cancel()
        job=viewModelScope.launch {
            launch { while(isActive) { try { repo.watch(id) { refresh(id) } } catch(e:CancellationException) { throw e } catch(e:Exception) { delay(5000) } } }
            while(isActive) { refresh(id); delay(5000) }
        }
    }
    fun stop() { job?.cancel(); job=null }
    private suspend fun refresh(id:String) = mutex.withLock {
        try {
            val detail=repo.detail(id)
            if(!detail.isMember) { _state.value=CommunityChatState(loading=false,error="Kamu bukan anggota komunitas ini."); return@withLock }
            val rows=repo.messages(id,limit=limit)
            val names=try { repo.names(rows.map { it.userId }) } catch(e:CancellationException){throw e} catch(e:Exception){emptyMap()}
            _state.update { it.copy(detail=detail,messages=rows,names=names,loading=false,error=null,more=rows.size==limit) }
        } catch(e:CancellationException){throw e} catch(e:Exception){ _state.update { it.copy(detail=null,messages=emptyList(),names=emptyMap(),loading=false,error=e.message ?: "Gagal memuat chat") } }
    }
    fun more(id:String) { if(_state.value.more) viewModelScope.launch { limit+=30; refresh(id) } }
    fun send(id:String,text:String,done:()->Unit) = action(id) { require(text.trim().length in 1..1000); repo.send(id,text.trim()); done() }
    fun delete(id:String,messageId:String) = action(id) { repo.deleteMessage(messageId) }
    private fun action(id:String, block:suspend ()->Unit) { if(_state.value.busy) return; _state.update { it.copy(busy=true) }; viewModelScope.launch { try { block(); refresh(id) } catch(e:CancellationException){throw e} catch(e:Exception){_state.update { it.copy(error=e.message ?: "Operasi gagal") }} finally {_state.update {it.copy(busy=false)}} } }
}
