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

@Composable fun CommunityListScreen(onCommunityClick:(String)->Unit,onOpenChat:(String)->Unit,onAddCommunityClick:()->Unit,vm:CommunityViewModel=viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var q by remember { mutableStateOf(CommunityQuery()) }
    LaunchedEffect(q) { vm.list(q) }
    val latestQuery by rememberUpdatedState(q)
    val lifecycle=androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer=androidx.lifecycle.LifecycleEventObserver { _,event -> if(event==androidx.lifecycle.Lifecycle.Event.ON_RESUME) vm.list(latestQuery) }
        lifecycle.addObserver(observer); onDispose { lifecycle.removeObserver(observer) }
    }
    Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("Komunitas",style=MaterialTheme.typography.headlineMedium)
        Text("Ruang untuk berbagi dan tumbuh bersama.")
        TabRow(selectedTabIndex=if(q.mine) 1 else 0) {
            Tab(!q.mine,{q=q.copy(mine=false)},text={Text("Jelajahi")})
            Tab(q.mine,{q=q.copy(mine=true)},text={Text("Komunitas Saya")})
        }
        OutlinedTextField(q.search,{q=q.copy(search=it)},label={Text("Cari komunitas")},singleLine=true,modifier=Modifier.fillMaxWidth())
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            CommunityChoice(if(q.category.isEmpty()) "Semua kategori" else communityCategories[q.category] ?: q.category, listOf("" to "Semua kategori")+communityCategories.toList(),{q=q.copy(category=it)},Modifier.weight(1f))
            CommunityChoice(q.sort,listOf("Terbaru","Terlama","Nama A–Z","Anggota terbanyak").map { it to it },{q=q.copy(sort=it)},Modifier.weight(1f))
        }
        Row { Button(onAddCommunityClick){Text("+ Buat komunitas")}; TextButton({vm.list(q)}){Text("Refresh")} }
        state.error?.let { Text(it,color=MaterialTheme.colorScheme.error); TextButton({vm.list(q)}){Text("Coba lagi")} }
        LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(state.rows,key={it.id}) { row -> Column { CommunityCard(row.toCommunity(),row.memberCount,row.isMember,{if(row.isMember)onOpenChat(row.id) else onCommunityClick(row.id)},{onCommunityClick(row.id)}); Text(communityCategories[row.category] ?: row.category,style=MaterialTheme.typography.labelMedium) } }
            if(state.loading) item { CircularProgressIndicator() }
            if(!state.loading && state.rows.isEmpty() && state.error==null) item { Text(if(q.mine) "Kamu belum bergabung dengan komunitas." else "Belum ada komunitas yang cocok.") }
            if(!state.loading && state.more && state.rows.isNotEmpty()) item { TextButton({vm.more()}){Text("Muat lebih banyak")} }
        }
    }
}
@Composable internal fun CommunityChoice(label:String,choices:List<Pair<String,String>>,onSelect:(String)->Unit,modifier:Modifier=Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) { OutlinedButton({open=true},modifier=Modifier.fillMaxWidth()){Text(label)}; DropdownMenu(open,{open=false}) { choices.forEach { (key,title)-> DropdownMenuItem(text={Text(title)},onClick={open=false;onSelect(key)}) } } }
}
