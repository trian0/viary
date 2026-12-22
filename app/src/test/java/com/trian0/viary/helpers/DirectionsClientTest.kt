package com.trian0.viary.helpers

import android.util.Log
import com.trian0.viary.data.models.GeoPoint
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectionsClientTest {

    private val httpClient = mockk<OkHttpClient>()
    private val trip = listOf(GeoPoint(-23.5, -46.6), GeoPoint(-22.9, -43.1))

    private fun answerWith(code: Int) {
        val json = """{"routes":[{"geometry":{"coordinates":[[-46.6,-23.5],[-43.1,-22.9]]}}]}"""
        every { httpClient.newCall(any()).execute() } answers {
            Response.Builder()
                .request(Request.Builder().url("https://api.mapbox.com/").build())
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("")
                .body(json.toResponseBody())
                .build()
        }
    }

    @Test
    fun `route - a mesma viagem nao e consultada de novo`() = runTest {
        answerWith(200)
        val client = DirectionsClient(httpClient, "token")

        val first = client.route(trip)

        assertEquals(first, client.route(trip.toList()))
        verify(exactly = 1) { httpClient.newCall(any()).execute() }
    }

    @Test
    fun `route - falha nao fica guardada`() = runTest {
        mockkStatic(Log::class)
        every { Log.w(any(), any<String>()) } returns 0
        val client = DirectionsClient(httpClient, "token")
        answerWith(500)
        assertTrue(client.route(trip).isEmpty())

        answerWith(200)

        assertEquals(2, client.route(trip).size)
        unmockkStatic(Log::class)
    }

    @Test
    fun `parseRoute - converte coordenadas lng,lat em GeoPoint`() {
        val json = """
            {"code":"Ok","routes":[{"geometry":{"type":"LineString",
            "coordinates":[[-46.6,-23.5],[-45.0,-23.0],[-43.1,-22.9]]}}]}
        """.trimIndent()

        assertEquals(
            listOf(GeoPoint(-23.5, -46.6), GeoPoint(-23.0, -45.0), GeoPoint(-22.9, -43.1)),
            DirectionsClient.parseRoute(json)
        )
    }

    @Test(expected = JSONException::class)
    fun `parseRoute - sem rotas na resposta lanca JSONException`() {
        DirectionsClient.parseRoute("""{"code":"NoRoute","routes":[]}""")
    }

    @Test
    fun `windows - ate 25 pontos gera uma requisicao`() {
        val points = List(25) { GeoPoint(it + 1.0, it + 1.0) }

        assertEquals(listOf(points), DirectionsClient.windows(points))
    }

    @Test
    fun `windows - acima de 25 pontos sobrepoe o ultimo ponto de cada janela`() {
        val points = List(30) { GeoPoint(it + 1.0, it + 1.0) }

        val windows = DirectionsClient.windows(points)

        assertEquals(2, windows.size)
        assertEquals(25, windows[0].size)
        assertEquals(6, windows[1].size)
        assertEquals(windows[0].last(), windows[1].first())
        assertEquals(points.last(), windows[1].last())
    }
}
