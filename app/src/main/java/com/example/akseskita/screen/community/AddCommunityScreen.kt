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

@Composable fun AddCommunityScreen(onBack:()->Unit,onSaved:(String)->Unit) = CommunityFormScreen(null,onBack,onSaved)
@Composable fun CommunityFormScreen(id:String?,onBack:()->Unit,onSaved:(String)->Unit,vm:CommunityViewModel=viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }; var desc by remember { mutableStateOf("") }; var category by remember { mutableStateOf("general_inclusion") }
    LaunchedEffect(id){if(id!=null)vm.detail(id)}
    LaunchedEffect(state.detail?.id){state.detail?.let {name=it.name;desc=it.description.orEmpty();category=it.category}}
    val canEdit=id==null || (state.detail?.createdBy!=null && state.detail?.createdBy==vm.uid())
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        TextButton(onBack){Text("‹ Kembali")}; Text(if(id==null)"Buat Komunitas" else "Edit Komunitas",style=MaterialTheme.typography.headlineSmall)
        CommunityAvatar(null,name)
        OutlinedTextField(name,{name=it.take(80)},label={Text("Nama komunitas")},modifier=Modifier.fillMaxWidth(),singleLine=true)
        CommunityChoice(communityCategories[category] ?: category,communityCategories.toList(),{category=it},Modifier.fillMaxWidth())
        OutlinedTextField(desc,{desc=it.take(500)},label={Text("Deskripsi komunitas")},modifier=Modifier.fillMaxWidth(),minLines=4)
        Text("${desc.length}/500")
        state.error?.let {Text(it,color=MaterialTheme.colorScheme.error)}
        if(state.loading) CircularProgressIndicator()
        Button({vm.save(id,name,desc,category,onSaved)},enabled=!state.loading && canEdit,modifier=Modifier.fillMaxWidth()){Text("Simpan Komunitas")}
    }
}
