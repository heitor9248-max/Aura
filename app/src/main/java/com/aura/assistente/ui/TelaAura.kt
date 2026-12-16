package com.aura.assistente.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TelaAura(vm: AuraViewModel = viewModel()) {

    var texto by remember { mutableStateOf("") }

    val permissoes = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { }
    LaunchedEffect(Unit) {
        permissoes.launch(arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CAMERA,
            Manifest.permission.SET_ALARM,
            Manifest.permission.POST_NOTIFICATIONS
        ))
    }

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF0B1B3A), Color(0xFF1E1B4B))))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(6.dp))
            Text(vm.nome(), color = Color(0xFF67E8F9),
                fontSize = 30.sp, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(4.dp))
            EsferaAura(ativa = vm.ouvindo || vm.processando)

            Text(
                when {
                    vm.ouvindo -> "Estou ouvindo..."
                    vm.processando -> "Pensando..."
                    vm.escutaContinua -> "Escutando \"Aura\"..."
                    else -> "Toque no microfone ou ligue a escuta continua"
                },
                color = Color(0xFFA5B4FC), fontSize = 15.sp)

            Spacer(Modifier.height(8.dp))

            // ---- Botao de escuta continua (palavra-chave) ----
            Button(
                onClick = {
                    if (vm.escutaContinua) vm.desligarEscutaContinua()
                    else vm.ligarEscutaContinua()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (vm.escutaContinua) Color(0xFF7C3AED)
                                     else Color(0xFF1E293B),
                    contentColor = Color.White),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    if (vm.escutaContinua) "● Escuta continua LIGADA"
                    else "Ligar escuta continua (palavra \"Aura\")",
                    fontSize = 13.sp)
            }

            if (vm.aviso.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(vm.aviso, color = Color(0xFF94A3B8), fontSize = 12.sp)
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(vm.conversa.reversed()) { m ->
                    val ehAura = m.de == "aura"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (ehAura) Arrangement.Start
                                               else Arrangement.End
                    ) {
                        Surface(
                            color = if (ehAura) Color(0xFF1E293B) else Color(0xFF22D3EE),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Text(
                                m.texto,
                                modifier = Modifier.padding(12.dp),
                                color = if (ehAura) Color.White else Color(0xFF06202B),
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escreva um comando...") },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF22D3EE),
                        unfocusedBorderColor = Color(0xFF334155))
                )
                IconButton(onClick = {
                    if (texto.isNotBlank()) { vm.enviar(texto); texto = "" }
                }) {
                    Icon(Icons.Default.Send, "Enviar", tint = Color(0xFF22D3EE))
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { vm.limparConversa() }) {
                    Icon(Icons.Default.Delete, "Limpar", tint = Color(0xFF94A3B8))
                }

                FloatingActionButton(
                    onClick = { if (vm.ouvindo) vm.parar() else vm.ouvir() },
                    containerColor = if (vm.ouvindo) Color(0xFFEF4444) else Color(0xFF22D3EE),
                    contentColor = Color(0xFF06202B),
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(Icons.Default.Mic, "Falar", modifier = Modifier.size(34.dp))
                }

                Spacer(Modifier.width(48.dp))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
