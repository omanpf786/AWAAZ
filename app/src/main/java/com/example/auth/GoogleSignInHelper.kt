package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

sealed interface GoogleSignInOutcome {
  data class Success(
    val userId: String,
    val email: String,
    val displayName: String,
    val photoUrl: String?,
  ) : GoogleSignInOutcome

  data object Cancelled : GoogleSignInOutcome

  data class NotConfigured(val message: String) : GoogleSignInOutcome

  data class Error(val message: String) : GoogleSignInOutcome
}

object GoogleSignInHelper {
  private const val PLACEHOLDER_CLIENT_ID = "YOUR_GOOGLE_WEB_CLIENT_ID"

  fun isConfigured(): Boolean {
    val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
    return webClientId.isNotEmpty() && webClientId != PLACEHOLDER_CLIENT_ID
  }

  suspend fun signInWithGoogle(context: Context): GoogleSignInOutcome {
    val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
    if (webClientId.isEmpty() || webClientId == PLACEHOLDER_CLIENT_ID) {
      return GoogleSignInOutcome.NotConfigured(
        "Google Sign-In needs a Web Client ID in AI Studio Secrets (GOOGLE_WEB_CLIENT_ID). Use email sign-in or registration below."
      )
    }
    val activity = context.findActivity()
      ?: return GoogleSignInOutcome.Error("Unable to open Google Sign-In from this screen.")

    return try {
      val credentialManager = CredentialManager.create(activity)
      val response = try {
        val signInButtonOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val buttonRequest = GetCredentialRequest.Builder()
          .addCredentialOption(signInButtonOption)
          .build()
        credentialManager.getCredential(context = activity, request = buttonRequest)
      } catch (_: NoCredentialException) {
        val googleIdOption = GetGoogleIdOption.Builder()
          .setFilterByAuthorizedAccounts(false)
          .setServerClientId(webClientId)
          .setAutoSelectEnabled(false)
          .build()
        val fallbackRequest = GetCredentialRequest.Builder()
          .addCredentialOption(googleIdOption)
          .build()
        credentialManager.getCredential(context = activity, request = fallbackRequest)
      }
      val credential = response.credential
      if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
      ) {
        val googleId = GoogleIdTokenCredential.createFrom(credential.data)
        val email = googleId.id
        val name = googleId.displayName?.takeIf { it.isNotBlank() }
          ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
        GoogleSignInOutcome.Success(
          userId = "google_${email.lowercase()}",
          email = email,
          displayName = name,
          photoUrl = googleId.profilePictureUri?.toString(),
        )
      } else {
        GoogleSignInOutcome.Error("Unexpected credential type returned by Google.")
      }
    } catch (_: GetCredentialCancellationException) {
      GoogleSignInOutcome.Cancelled
    } catch (_: NoCredentialException) {
      GoogleSignInOutcome.Error("No Google account found on this device. Add a Google account in Settings or sign in with email.")
    } catch (e: GetCredentialException) {
      GoogleSignInOutcome.Error(e.errorMessage?.toString() ?: "Google Sign-In could not be completed.")
    } catch (e: Exception) {
      GoogleSignInOutcome.Error(e.localizedMessage ?: "Google Sign-In failed.")
    }
  }

  suspend fun clearGoogleSession(context: Context) {
    withContext(NonCancellable) {
      runCatching {
        CredentialManager.create(context.applicationContext)
          .clearCredentialState(ClearCredentialStateRequest())
      }
    }
  }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}
