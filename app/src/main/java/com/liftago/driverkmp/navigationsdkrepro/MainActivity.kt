package com.liftago.driverkmp.navigationsdkrepro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.NavigationView
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.Waypoint
import com.liftago.driverkmp.navigationsdkrepro.ui.theme.NavigationSDKReproTheme

// Hardcoded destination: Wenceslas Square, Prague
private const val PRAGUE_LAT = 50.0814
private const val PRAGUE_LNG = 14.4272

class MainActivity : ComponentActivity() {

    private var navigationView: NavigationView? = null
    private var navigator: Navigator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavigationSDKReproTheme {
                MainScreen(
                    activity = this,
                    savedInstanceState = savedInstanceState,
                    onNavigationViewCreated = { view ->
                        navigationView = view
                        view.onCreate(savedInstanceState)
                    },
                    onPermissionsGranted = { initNavigator() },
                    onNavigateClick = { startNavigationToPrague() }
                )
            }
        }
    }

    fun initNavigator() {
        NavigationApi.getNavigator(this, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(nav: Navigator) {
                navigator = nav
            }

            override fun onError(errorCode: Int) {
                Toast.makeText(this@MainActivity, "Navigator initialization failed: $errorCode", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun startNavigationToPrague() {
        val nav = navigator ?: return
        val waypoint = Waypoint.builder()
            .setLatLng(PRAGUE_LAT, PRAGUE_LNG)
            .build()
        nav.setDestination(waypoint).setOnResultListener { code ->
            if (code == Navigator.RouteStatus.OK) {
                nav.startGuidance()
            } else {
                Toast.makeText(this, "Failed to set destination: $code", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        navigationView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        navigationView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        navigationView?.onPause()
    }

    override fun onStop() {
        super.onStop()
        navigationView?.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        navigationView?.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        navigationView?.onSaveInstanceState(outState)
    }

    override fun addMenuProvider(
        p0: MenuProvider,
        p1: LifecycleOwner,
        p2: Lifecycle.State
    ) {
        Unit
    }
}

@Composable
private fun MainScreen(
    activity: MainActivity,
    savedInstanceState: Bundle?,
    onNavigationViewCreated: (NavigationView) -> Unit,
    onPermissionsGranted: () -> Unit,
    onNavigateClick: () -> Unit,
) {
    var permissionsGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        permissionsGranted = granted
        if (granted) onPermissionsGranted()
    }

    LaunchedEffect(Unit) {
        if (permissionsGranted) {
            onPermissionsGranted()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            )
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                factory = { ctx ->
                    NavigationView(ctx).also {
                        onNavigationViewCreated(it)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            Button(
                onClick = onNavigateClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            ) {
                Text("Navigate to Wenceslas Square, Prague")
            }
        }
    }
}
