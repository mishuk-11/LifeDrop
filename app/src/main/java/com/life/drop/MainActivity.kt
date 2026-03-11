package com.life.drop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels // Import for by viewModels()
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.life.drop.ui.navigation.NavGraph
import com.life.drop.ui.theme.LifeDropTheme
import com.life.drop.viewmodel.AuthViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // FIX 1: Use the standard Hilt delegation to get the ViewModel
    private val authViewModel: AuthViewModel by viewModels()

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var googleSignInIntent: Intent

    // The launcher is declared here to handle the result later
    private lateinit var signInLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize Google Sign-In Options (GSO)
        // CRITICAL: R.string.default_web_client_id must exist in your strings.xml
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            // CRITICAL: Request ID token for Firebase Authentication
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        // 2. Create the Google Sign-In client
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // 3. Create the Intent (This is what you launch)
        googleSignInIntent = googleSignInClient.signInIntent

        // 4. Initialize the Activity Result Launcher
        signInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val intent = result.data
                val task = GoogleSignIn.getSignedInAccountFromIntent(intent)

                try {
                    val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
                    // Pass the ID token to the ViewModel for Firebase Auth
                    account.idToken?.let { idToken ->
                        authViewModel.handleSignInResult(idToken)
                    }
                } catch (e: com.google.android.gms.common.api.ApiException) {
                    // Log sign-in failure if needed
                }
            }
        }

        setContent {
            LifeDropTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SetupNavGraph(
                        googleSignInIntent = googleSignInIntent,
                        signInLauncher = signInLauncher,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun SetupNavGraph(
    googleSignInIntent: Intent,
    signInLauncher: ActivityResultLauncher<Intent>,
    authViewModel: AuthViewModel // Accept the ViewModel as a parameter
) {
    val navController = rememberNavController()

    NavGraph(
        navController = navController,
        authViewModel = authViewModel,
        googleSignInIntent = googleSignInIntent,
        signInLauncher = signInLauncher
    )
}