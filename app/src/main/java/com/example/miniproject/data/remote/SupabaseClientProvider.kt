package com.example.miniproject.data.remote

import com.example.miniproject.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

object SupabaseClientProvider {
    val client: SupabaseClient? by lazy {
        val url = BuildConfig.SUPABASE_URL.trim().trim('"', '\'').trimEnd('/')
        val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim().trim('"', '\'')
        if (url.isNotBlank() && key.isNotBlank()) {
            try {
                createSupabaseClient(
                    supabaseUrl = url,
                    supabaseKey = key
                ) {
                    install(Postgrest) {
                        serializer = KotlinXSerializer(Json {
                            ignoreUnknownKeys = true
                            coerceInputValues = true
                            isLenient = true
                        })
                    }
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    val isAvailable: Boolean
        get() = client != null
}
