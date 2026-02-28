package com.floapp.agriflo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.floapp.agriflo.ui.navigation.FloNavGraph
import com.floapp.agriflo.ui.theme.FloTheme
import com.floapp.agriflo.ui.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Hilt-injected ViewModel. We use viewModels() here (not hiltViewModel())
    // because we are in an Activity, not a Composable.
    // HomeViewModel.isLoading starts as `true` and flips to `false` once the
    // Room Flow emits its first batch of crops — i.e., the DB is ready.
    private val homeViewModel: HomeViewModel by viewModels()

    // Safety-net timestamp: if Room takes more than 2 s (e.g. first-launch
    // SQLCipher key generation), force the splash to exit anyway so the app
    // never appears frozen. Under normal conditions isLoading flips false
    // well within 500 ms and this threshold is never reached.
    private val splashStartMs = System.currentTimeMillis()
    private val splashMaxMs   = 2_000L

    override fun onCreate(savedInstanceState: Bundle?) {

        // ── Splash screen ─────────────────────────────────────────────────────
        // installSplashScreen() MUST be called before super.onCreate() so the
        // splash theme is active before the window is attached.
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // Keep the splash visible while the initial Room DB cache is loading.
        //
        // setKeepOnScreenCondition is evaluated on every frame:
        //   - returns true  → splash stays on screen
        //   - returns false → splash exits with the default scale-up animation
        //
        // Primary condition: homeViewModel.isLoading becomes false once Room
        // emits its first crop batch (HomeViewModel uses SharingStarted.Eagerly
        // so the Flow starts immediately when the ViewModel is created above).
        //
        // Safety-net: if 2 000 ms elapse and isLoading is still true, exit
        // anyway — this prevents a frozen splash on slow first launches.
        splashScreen.setKeepOnScreenCondition {
            homeViewModel.isLoading.value &&
                (System.currentTimeMillis() - splashStartMs) < splashMaxMs
        }

        enableEdgeToEdge()
        setContent {
            FloTheme {
                FloNavGraph()
            }
        }
    }
}
