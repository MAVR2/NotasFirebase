package org.utl.notasfirebaseapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.database.*
import com.google.firebase.database.DatabaseReference
import org.utl.notasfirebaseapp.ui.theme.NotasFirebaseAppTheme

class MainActivity : ComponentActivity() {
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        dbRef = FirebaseDatabase.getInstance().getReference("notas")

        setContent {
            NotasFirebaseAppTheme {
                NotasScreen(dbRef)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotasScreen(dbRef: DatabaseReference) {
    var nota by remember { mutableStateOf("") }
    var listaNotas by remember { mutableStateOf(listOf<String>()) }

    // Leer datos en tiempo real
    LaunchedEffect(Unit) {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val notas = mutableListOf<String>()
                for (dato in snapshot.children) {
                    val texto = dato.getValue(String::class.java)
                    texto?.let { notas.add(it) }
                }
                listaNotas = notas
            }

            override fun onCancelled(error: DatabaseError) {
                // Manejo de errores si se desea
            }
        })
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Notas Firebase") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = nota,
                onValueChange = { nota = it },
                label = { Text("Escribe una nota") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val id = dbRef.push().key ?: ""
                    dbRef.child(id).setValue(nota)
                    nota = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar nota")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Notas guardadas:")
            Spacer(modifier = Modifier.height(8.dp))
            listaNotas.forEach {
                Text("• $it")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotasPreview() {
    NotasFirebaseAppTheme {
        NotasScreen(FirebaseDatabase.getInstance().getReference("notas"))
    }
}
