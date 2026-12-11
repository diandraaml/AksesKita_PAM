package com.example.akseskita.screen.community
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.akseskita.components.*
import com.example.akseskita.model.*
import com.example.akseskita.viewmodel.*

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun chatTime(s:String?):String = runCatching { Instant.parse(s).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd MMM HH:mm")) }.getOrDefault("")
@OptIn(ExperimentalFoundationApi::class)
@Composable fun ChatScreen(communityId:String,onBack:()->Unit,onInfo:()->Unit,vm:CommunityChatViewModel=viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var input by remember {mutableStateOf("")}; var selected by remember {mutableStateOf<Message?>(null)}; var confirm by remember {mutableStateOf<Message?>(null)}
    LaunchedEffect(state.messages, state.detail) {
        if (selected != null && (state.detail?.isMember != true || state.messages.none { it.id == selected?.id && it.deletedAt == null })) selected = null
        if (confirm != null && (state.detail?.isMember != true || state.messages.none { it.id == confirm?.id && it.deletedAt == null })) confirm = null
    }
    val clipboard=LocalClipboardManager.current
    val list=rememberLazyListState()
    val lifecycle=androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle,communityId){val observer=androidx.lifecycle.LifecycleEventObserver { _,e-> when(e){androidx.lifecycle.Lifecycle.Event.ON_START->vm.start(communityId);androidx.lifecycle.Lifecycle.Event.ON_STOP->vm.stop();else->Unit} }; lifecycle.addObserver(observer); onDispose{lifecycle.removeObserver(observer);vm.stop()}}
    Column(Modifier.fillMaxSize().imePadding().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically){TextButton(onBack){Text("‹ Kembali")}; Column(Modifier.weight(1f)){Text(state.detail?.name ?: "Group Chat",style=MaterialTheme.typography.titleMedium);Text("${state.detail?.memberCount ?: 0} anggota")};TextButton(onInfo){Text("Info")}}
        state.error?.let {Text(it,color=MaterialTheme.colorScheme.error)}
        if(state.loading) CircularProgressIndicator()
        LazyColumn(Modifier.weight(1f),state=list,reverseLayout=true,verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(state.messages,key={it.id}) { msg ->
                val mine=msg.userId==vm.uid()
                Column { ChatBubble(if(msg.deletedAt!=null)"Pesan telah dihapus" else msg.message,state.names[msg.userId] ?: "Anggota AksesKita",chatTime(msg.createdAt),mine,Modifier.combinedClickable(onClick={if(msg.deletedAt==null)selected=msg},onLongClick={if(msg.deletedAt==null)selected=msg})); if(mine && msg.deletedAt==null) TextButton({confirm=msg},modifier=Modifier.align(Alignment.End),enabled=!state.busy){Text("Hapus pesan")} }
            }
            if(state.more && state.messages.isNotEmpty()) item {TextButton({vm.more(communityId)}){Text("Muat pesan lama")}}
            if(state.messages.isEmpty() && !state.loading && state.detail?.isMember==true) item {Text("Belum ada percakapan. Mulai dengan menyapa!")}
        }
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) { OutlinedTextField(input,{input=it.take(1000)},modifier=Modifier.weight(1f),placeholder={Text("Tulis pesan...")},maxLines=4); Button({vm.send(communityId,input){input=""}},enabled=input.isNotBlank() && !state.busy && state.detail?.isMember==true){Text("Kirim")} }
    }
    selected?.let {msg->AlertDialog(onDismissRequest={selected=null},title={Text("Tindakan pesan")},text={Column {TextButton({clipboard.setText(AnnotatedString(msg.message));selected=null}){Text("Salin pesan")};if(msg.userId==vm.uid())TextButton({selected=null;confirm=msg}){Text("Hapus pesan")}}},confirmButton={TextButton({selected=null}){Text("Tutup")}})}
    confirm?.let {msg->AlertDialog(onDismissRequest={confirm=null},title={Text("Hapus pesan?")},text={Text("Isi pesan akan dihapus untuk seluruh anggota.")},confirmButton={TextButton({confirm=null;vm.delete(communityId,msg.id)}){Text("Hapus")}},dismissButton={TextButton({confirm=null}){Text("Batal")}})}
}
