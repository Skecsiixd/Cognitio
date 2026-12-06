package com.example.cognitio

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults.colors
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cognitio.data.SupabaseProvider
import com.example.cognitio.ui.theme.CognitioTheme
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CognitioTheme {
                CognitioApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun CognitioApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScaffold(onBeginTest = { navController.navigate("night_test") })
        }
        composable("night_test") {
            NightTest { navController.popBackStack() }
        }
    }
}

@Composable
private fun MainScaffold(onBeginTest: () -> Unit) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    val backgroundColor = Color(0xFFF7F1E5)

    NavigationSuiteScaffold(
        containerColor = backgroundColor,
        navigationSuiteColors = colors(backgroundColor),
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = { Icon(painterResource(it.icon), contentDescription = it.label) },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = backgroundColor
        ) { innerPadding ->
            when (currentDestination) {
                AppDestinations.HOME -> HomeScreen(
                    onBeginTest = onBeginTest,
                    modifier = Modifier.padding(innerPadding)
                )

                AppDestinations.RESULTS -> ResultsScreen(Modifier.padding(innerPadding))
                AppDestinations.SETTINGS -> SettingsScreen(Modifier.padding(innerPadding))
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    HOME("Főoldal", R.drawable.ic_home),
    RESULTS("Eredmények", R.drawable.ic_favorite),
    SETTINGS("Beállítások", R.drawable.ic_account_box),

}

@Composable
fun ScreenTimeElement(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var hasAccess by remember { mutableStateOf(hasUsageAccess(context)) }
    var minutes by remember { mutableLongStateOf(0L) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasAccess = hasUsageAccess(context)
        if (hasAccess) minutes = todayScreenTimeMs(context) / 60_000
    }


    if (hasAccess) {
        Text("Mai képernyőidő: ${minutes / 60} óra ${minutes % 60} perc", modifier = modifier)
    } else {
        Text("HIBA: Nincs hozzáférés", modifier = modifier)

    }

}

@Composable
fun HomeScreen(modifier: Modifier = Modifier, onBeginTest: () -> Unit) {


    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Jo napot!", fontSize = 20.sp)
        ProvideTextStyle(TextStyle(fontSize = 24.sp)) {
            ScreenTimeElement()
        }
        Button(onClick = { onBeginTest() }, modifier = Modifier.size(200.dp)) {
            Text("BEGIN TEST", fontSize = 25.sp)
        }
    }


}


@Composable
fun ResultsScreen(modifier: Modifier = Modifier) {
    Calendar(modifier = modifier)
}

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var hasAccess by remember { mutableStateOf(hasUsageAccess(context)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hasAccess = hasUsageAccess(context) }
    var showSDMT by remember { mutableStateOf(false) }
    if (showSDMT) {
        SDMT()
    } else {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val sessionStatus by SupabaseProvider.client.auth.sessionStatus.collectAsState()
            var signedIn by rememberSaveable { mutableStateOf(false) }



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

            if (signedIn) {
                Button(onClick = {
                    scope.launch {
                        SupabaseProvider.client.auth.signOut()
                    }
                }) {
                    Text("SIGN OUT")
                }
            } else {

                var email by rememberSaveable { mutableStateOf("") }
                var password by rememberSaveable { mutableStateOf("") }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("email") },
                    singleLine = true,
                    keyboardActions = KeyboardActions(
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("jelszo") },
                    singleLine = true,
                    keyboardActions = KeyboardActions(
                    ),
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


            if (hasAccess) {
                Text("Van engedely", fontSize = 50.sp)
            } else {
                Text("Nincs engedely")
                Button(onClick = { openUsageAccessSettings(context) }) {
                    Text("Használati hozzáférés engedélyezése")
                }
            }



            Button(onClick = { showSDMT = true }) {
                Text("jatekxd")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    CognitioTheme {
        HomeScreen(onBeginTest = {})
    }
}