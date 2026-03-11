package com.life.drop.ui.screens

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
//import com.life.drop.ui.navigation.Screen
import com.life.drop.util.Resource
import com.life.drop.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    navigateToHome: () -> Unit,
    googleSignInIntent: Intent,
    signInLauncher: ActivityResultLauncher<Intent>
) {
    val context = LocalContext.current
    val signInState by authViewModel.signInState.collectAsState()
    val isUserLoggedIn = authViewModel.isUserLoggedIn()

    // 1. Automatic Navigation if already logged in
    LaunchedEffect(isUserLoggedIn) {
        if (isUserLoggedIn) {
            navigateToHome()
        }
    }

    // 2. Handle the Firebase Sign-In Result
    LaunchedEffect(signInState) {
        when (val state = signInState) {
            is Resource.Success -> {
                Toast.makeText(context, "Sign In Successful!", Toast.LENGTH_SHORT).show()
                authViewModel.resetSignInState()
                navigateToHome()
            }
            is Resource.Error -> {
                Toast.makeText(context, "Sign In Failed: ${state.message}", Toast.LENGTH_LONG).show()
                authViewModel.resetSignInState()
            }
            else -> Unit // Loading or null
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text("LifeDrop", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(64.dp))

            Button(
                onClick = {
                    signInLauncher.launch(googleSignInIntent)
                },
                enabled = signInState !is Resource.Loading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (signInState is Resource.Loading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text("Sign In with Google")
                }
            }
        }
    }
}