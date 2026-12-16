package com.wavechord.app.bridge

import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.wavechord.app.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@CapacitorPlugin(name = "WaveChordAuth")
class WaveChordAuthPlugin : Plugin() {

    private val scope = CoroutineScope(Dispatchers.Main)

    @PluginMethod
    fun signInWithGoogle(call: PluginCall) {
        val activity = activity
        if (activity == null) {
            call.reject("Activity is null")
            return
        }

        val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (clientId.isBlank()) {
            call.reject("GOOGLE_WEB_CLIENT_ID is not configured in BuildConfig")
            return
        }

        scope.launch {
            try {
                val credentialManager = CredentialManager.create(activity)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val response = credentialManager.getCredential(activity, request)
                val credential = response.credential
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleCred.idToken
                    val ret = JSObject().apply {
                        put("idToken", idToken)
                        put("email", googleCred.id)
                        put("displayName", googleCred.displayName ?: "")
                        put("photoUrl", googleCred.profilePictureUri?.toString() ?: "")
                    }
                    call.resolve(ret)
                } else {
                    call.reject("Unsupported credential type returned")
                }
            } catch (_: GetCredentialCancellationException) {
                call.reject("Google sign-in was cancelled.")
            } catch (e: Exception) {
                call.reject("Google sign-in failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }
}
