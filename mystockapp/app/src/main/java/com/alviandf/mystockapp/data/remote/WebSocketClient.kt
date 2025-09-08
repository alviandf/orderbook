package com.alviandf.mystockapp.data.remote

import android.util.Log
import com.alviandf.mystockapp.data.model.WsMessageDto
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.serialization.json.Json
import okhttp3.*
import okio.ByteString
import java.util.concurrent.TimeUnit


class WebSocketClient(private val url: String) {
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private var ws: WebSocket? = null

    private val incoming = Channel<WsMessageDto>(Channel.BUFFERED)
    val incomingFlow = incoming.receiveAsFlow()

    private val json = Json { ignoreUnknownKeys = true }

    fun connect() {
        val req = Request.Builder().url(url).build()
        ws = client.newWebSocket(req, object : WebSocketListener() {

            override fun onOpen(webSocket: WebSocket, response: Response) {
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val msg = json.decodeFromString<WsMessageDto>(text)
                    incoming.trySend(msg)
                } catch (t: Throwable) {
                    Log.d("TAG", "onMessage: $t")
                }
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                onMessage(webSocket, bytes.utf8())
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(code, reason)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {

                Log.d("TAG", "onFailure: $t")
            }
        })
    }

    fun close() {
        Log.d("WebSocketClient", "Closing WebSocket connection")
        try {
            if (ws != null) {
                val closed = ws?.close(1000, "client_close")
                Log.d("WebSocketClient", "WebSocket close result: $closed")

                client.dispatcher.cancelAll()
                Log.d("WebSocketClient", "Canceled all dispatcher calls")
            } else {
                Log.d("WebSocketClient", "WebSocket was already null")
            }
        } catch (e: Exception) {
            Log.e("WebSocketClient", "Error closing WebSocket: ${e.message}")
        } finally {
            ws = null
        }
    }
}
