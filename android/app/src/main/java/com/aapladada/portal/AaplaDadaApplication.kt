package com.aapladada.portal

import android.app.Application
import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AaplaDadaApplication : Application() {
    companion object {
        private const val PREF_META = "aapla_dada_app_meta"
        private const val KEY_CLEAN_EPOCH = "clean_slate_epoch"
        private const val CURRENT_CLEAN_EPOCH = 7

        fun markForCacheClear(context: Context) {
            context.getSharedPreferences(PREF_META, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_CLEAN_EPOCH, 0)
                .commit()
        }
    }

    private val _isStorageReady = MutableStateFlow(false)
    val isStorageReady: StateFlow<Boolean> = _isStorageReady.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)

        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(
                PersistentCacheSettings.newBuilder()
                    .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                    .build()
            )
            .build()
        val db = FirebaseFirestore.getInstance()
        db.firestoreSettings = settings

        val metaPrefs = getSharedPreferences(PREF_META, Context.MODE_PRIVATE)
        if (metaPrefs.getInt(KEY_CLEAN_EPOCH, 0) < CURRENT_CLEAN_EPOCH) {
            getSharedPreferences("aapla_dada_citizen", Context.MODE_PRIVATE).edit().clear().commit()
            getSharedPreferences("aapla_dada_admin", Context.MODE_PRIVATE).edit().clear().commit()
            runCatching { cacheDir.deleteRecursively() }
            db.clearPersistence().addOnCompleteListener {
                metaPrefs.edit().putInt(KEY_CLEAN_EPOCH, CURRENT_CLEAN_EPOCH).commit()
                _isStorageReady.value = true
            }
        } else {
            _isStorageReady.value = true
        }
    }
}
