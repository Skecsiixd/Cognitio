package com.example.cognitio

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.cognitio.data.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch


@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sessionStatus by SupabaseProvider.client.auth.sessionStatus.collectAsState()
    var signedIn by rememberSaveable { mutableStateOf(false) }


    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val status = sessionStatus) {
            is SessionStatus.Initializing -> Text("betoltes...")
            is SessionStatus.Authenticated -> {
                Text("Bejelentkezve: ${status.session.user?.email ?: ""}")
                signedIn = true
            }

            is SessionStatus.NotAuthenticated -> {
                Text("nincs bejelentkezve")
                signedIn = false
            }

            is SessionStatus.RefreshFailure -> Text("hiba")
        }

        val scope = rememberCoroutineScope()


        var email by rememberSaveable { mutableStateOf("") }
        var password by rememberSaveable { mutableStateOf("") }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("jelszo") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            scope.launch {
                try {
                    SupabaseProvider.client.auth.signInWith(Email) {
                        this.email = email.trim()
                        this.password = password
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "sikertelen bejelentkezes", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }) {
            Text("LOG IN")
        }

    }
}
