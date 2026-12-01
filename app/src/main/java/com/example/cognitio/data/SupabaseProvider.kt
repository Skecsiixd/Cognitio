package com.example.cognitio.data

import com.example.cognitio.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

object SupabaseProvider {

    val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
    }


    suspend fun addTestResult(testType: String, score: Double, date: String) {
        client.from("Results").insert(
            TestResultInsert(testType, score, date)
        )
    }

    suspend fun getTestResults(): List<TestResult> {
        return client.from("Results")
            .select {
                order("test_date", Order.DESCENDING)
            }
            .decodeList<TestResult>()
    }
}