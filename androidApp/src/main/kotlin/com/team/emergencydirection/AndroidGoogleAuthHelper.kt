package com.team.emergencydirection

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.security.MessageDigest
import java.util.UUID

/**
 * Android Credential Manager Helper for Google Sign-In.
 * Interacts with Google Play Services to retrieve cryptographically verified Google ID tokens
 * for Firebase Authentication and strict school access control.
 */
class AndroidGoogleAuthHelper(private val context: Context) {

    companion object {
        // Web Client ID from Firebase Console (client_type = 3 in google-services.json)
        const val WEB_CLIENT_ID = "682799603574-l68sl5p072q0cls3vf687qvvbilfkq7h.apps.googleusercontent.com"
    }

    suspend fun getGoogleIdToken(): Result<Pair<String, String>> {
        val credentialManager = CredentialManager.create(context)
        val rawNonce = UUID.randomUUID().toString()

        val bytes = rawNonce.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(WEB_CLIENT_ID)
            .setNonce(hashedNonce)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(Pair(googleIdTokenCredential.idToken, googleIdTokenCredential.id))
            } else {
                Result.failure(Exception("Google Sign-In returned an unrecognized credential format."))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(Exception("Google Sign-In was cancelled."))
        } catch (e: NoCredentialException) {
            Result.failure(Exception("No Google Account found on device. Add a Google Account in device Settings."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Google Sign-In failed. Check internet connection or Play Services."))
        }
    }
}
