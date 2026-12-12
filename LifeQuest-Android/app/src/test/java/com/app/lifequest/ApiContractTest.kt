package com.app.lifequest

import com.app.lifequest.data.dto.remote.api.AuthApi
import com.app.lifequest.data.dto.remote.api.GoalApi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiContractTest {
    private lateinit var server: MockWebServer
    private lateinit var retrofit: Retrofit

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun registerSendsBackendRouteAndExpectedRequestFields() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(201).setBody("""
            {"id":"user-1","displayName":"Ada","email":"ada@example.com","message":"Registered"}
        """.trimIndent()))

        val result = retrofit.create(AuthApi::class.java)
            .register(com.app.lifequest.data.dto.remote.RegisterRequest("Ada", "ada@example.com", "password123"))

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/v1/auth/register", request.path)
        assertTrue(request.body.readUtf8().contains("\"displayName\":\"Ada\""))
        assertEquals("user-1", result.id)
    }

    @Test
    fun recommendationsDecodeNullableMissionAndDateFields() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""
            [{"code":"KEEP_MOMENTUM","title":"Keep your next step small","explanation":"Focus on the next task.","action":"VIEW_MISSIONS","missionId":null,"suggestedDate":null}]
        """.trimIndent()))

        val result = retrofit.create(GoalApi::class.java).getRecommendations("goal-1")

        assertEquals("/api/v1/goals/goal-1/recommendations", server.takeRequest().path)
        assertEquals("KEEP_MOMENTUM", result.single().code)
        assertNull(result.single().missionId)
        assertNull(result.single().suggestedDate)
    }
}

