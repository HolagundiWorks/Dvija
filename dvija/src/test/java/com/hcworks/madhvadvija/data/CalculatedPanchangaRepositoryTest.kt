package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.PanchangaPlaces
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** The repository against a local server that serves the static API layout, as the repository's raw files would. */
class CalculatedPanchangaRepositoryTest {

    private lateinit var server: ServerSocket
    private val monthRequests = AtomicInteger()
    private val requested = mutableListOf<String>()

    @Before
    fun start() {
        server = ServerSocket(0, 0, InetAddress.getLoopbackAddress())
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val socket = runCatching { server.accept() }.getOrNull() ?: break
                socket.use {
                    val path = it.getInputStream().bufferedReader().readLine().orEmpty().split(" ").getOrElse(1) { "" }
                    synchronized(requested) { requested += path }
                    val body = when (path) {
                        "/data/v1/panchanga/sringeri/2026-03.json" ->
                            fixture("month_sringeri_2026-03.json").also { monthRequests.incrementAndGet() }
                        "/data/v1/festivals.json" -> fixture("festivals.json")
                        else -> null
                    }?.toByteArray(Charsets.UTF_8)
                    val head = if (body == null) "HTTP/1.1 404 Not Found\r\nContent-Length: 0" else
                        "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.size}"
                    val out = it.getOutputStream()
                    out.write("$head\r\nConnection: close\r\n\r\n".toByteArray(Charsets.US_ASCII))
                    body?.let(out::write)
                    out.flush()
                }
            }
        }
    }

    @After
    fun stop() = server.close()

    private fun repository(base: String = "http://127.0.0.1:${server.localPort}/data/") =
        CalculatedPanchangaRepository(PanchangaApiClient(base), Dispatchers.Unconfined)

    @Test
    fun fetchesAMonthOnceAndAddsTheFestival() = runBlocking {
        val repository = repository()
        val sringeri = PanchangaPlaces.DEFAULT
        val day = repository.day("2026-03-27", sringeri)
        assertEquals("ಶ್ರೀ ರಾಮನವಮಿ", day.festivalKn)
        assertEquals("2026-03-28", repository.day("2026-03-28", sringeri).date)
        assertEquals(1, monthRequests.get())
        assertTrue(synchronized(requested) { "/data/v1/festivals.json" in requested })
    }

    @Test(expected = IOException::class)
    fun aMonthThatIsNotPublishedFails() {
        runBlocking { repository().day("2030-01-01", PanchangaPlaces.DEFAULT) }
    }

    @Test
    fun anEmptyAddressIsOff() = assertFalse(repository(" ").isConfigured)

    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource("panchanga-api/$name")) { name }.readText(Charsets.UTF_8)
}
