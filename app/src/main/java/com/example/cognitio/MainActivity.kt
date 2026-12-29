package com.example.cognitio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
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
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch
import java.time.LocalDate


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
    val sessionStatus by SupabaseProvider.client.auth.sessionStatus.collectAsState()

    when (sessionStatus) {
        is SessionStatus.Initializing -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is SessionStatus.Authenticated -> {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "main") {
                composable("main") {
                    MainScaffold(onBeginTest = { navController.navigate("night_test") })
                }
                composable("night_test") {
                    BackHandler { }
                    NightTest { navController.popBackStack() }
                }
            }
        }

        is SessionStatus.NotAuthenticated,
        is SessionStatus.RefreshFailure -> {
            LoginScreen()
        }
    }
}

@Composable
private fun MainScaffold(onBeginTest: () -> Unit) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (currentDestination) {
                AppDestinations.HOME -> HomeScreen(onBeginTest = onBeginTest)
                AppDestinations.RESULTS -> ResultsScreen()
                AppDestinations.SETTINGS -> SettingsScreen()
            }
        }
        CognitioBottomBar(
            current = currentDestination,
            onSelect = { currentDestination = it }
        )
    }
}


enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    HOME("Főoldal", R.drawable.ic_home),
    RESULTS("Eredmények", R.drawable.ic_results),
    SETTINGS("Beállítások", R.drawable.ic_settings),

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
    val sessionStatus by SupabaseProvider.client.auth.sessionStatus.collectAsState()
    val username = when (val status = sessionStatus) {
        is SessionStatus.Authenticated -> status.session.user?.email?.substringBefore('@')
            ?.replaceFirstChar { it.uppercaseChar() }
            ?: " "

        else -> "guest"
    }
    var showtestbutton by rememberSaveable { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        Text(
            "Jo napot, $username!",
            fontSize = 20.sp
        )
        ProvideTextStyle(TextStyle(fontSize = 24.sp)) {
            ScreenTimeElement()
        }
        LaunchedEffect(Unit) {
            val results = SupabaseProvider.getTestResults()
            showtestbutton = !results.any { it.testDate == LocalDate.now().toString() }
        }
        when (showtestbutton) {
            null -> CircularProgressIndicator()
            true -> Button(onClick = { onBeginTest() }, modifier = Modifier.size(200.dp)) {
                Text("BEGIN TEST", fontSize = 25.sp)
            }

            false -> Text("mara megvan a teszt koszi ugyi vagy")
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
    val scope = rememberCoroutineScope()
    val sessionStatus by SupabaseProvider.client.auth.sessionStatus.collectAsState()
    val signedIn = sessionStatus is SessionStatus.Authenticated


    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hasAccess = hasUsageAccess(context) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (signedIn) {
            Button(onClick = {
                scope.launch {
                    SupabaseProvider.client.auth.signOut()
                }
            }) {
                Text("SIGN OUT")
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


    }
}


@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    CognitioTheme {
        HomeScreen(onBeginTest = {})
    }
}