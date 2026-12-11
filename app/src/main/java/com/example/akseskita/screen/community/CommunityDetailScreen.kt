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

@Composable fun CommunityDetailScreen(communityId:String,onBack:()->Unit,onOpenChat:()->Unit,onEdit:()->Unit,onLeft:()->Unit,vm:CommunityViewModel=viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(communityId){vm.detail(communityId)}
    val lifecycle=androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle,communityId){val observer=androidx.lifecycle.LifecycleEventObserver { _,e->if(e==androidx.lifecycle.Lifecycle.Event.ON_RESUME)vm.detail(communityId)}; lifecycle.addObserver(observer); onDispose{lifecycle.removeObserver(observer)}}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        TextButton(onBack){Text("‹ Kembali")}; Text("Detail Komunitas",style=MaterialTheme.typography.headlineSmall)
        if(state.loading) CircularProgressIndicator()
        state.error?.let {Text(it,color=MaterialTheme.colorScheme.error);TextButton({vm.detail(communityId)}){Text("Coba lagi")}}
        state.detail?.let { d ->
            CommunityAvatar(d.imageUrl,d.name); Text(d.name,style=MaterialTheme.typography.headlineMedium); Text(communityCategories[d.category] ?: d.category); Text("${d.memberCount} anggota • Komunitas terbuka"); Text(d.description.orEmpty())
            val owner=d.createdBy!=null && d.createdBy==vm.uid()
            if(owner) { Text("Kamu adalah pemilik"); OutlinedButton(onEdit,enabled=!state.loading){Text("Edit komunitas")} }
            if(d.isMember) {Button(onOpenChat,enabled=!state.loading){Text("Buka Chat")}; if(!owner) OutlinedButton({confirm=true},enabled=!state.loading){Text("Keluar dari komunitas")} }
            else Button({vm.join(communityId,onOpenChat)},enabled=!state.loading){Text("Bergabung dengan Komunitas")}
        }
    }
    if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("Keluar komunitas?")},text={Text("Kamu tidak dapat membaca pesan setelah keluar.")},confirmButton={TextButton({confirm=false;vm.leave(communityId,onLeft)}){Text("Keluar")}},dismissButton={TextButton({confirm=false}){Text("Batal")}})
}
