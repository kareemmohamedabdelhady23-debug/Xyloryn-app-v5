package com.xyloryn.owner.notifications

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

enum class MqttConnState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

object XylorynMqttBridge {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val packetIdCounter = AtomicInteger(1)

    private val _state = MutableStateFlow(MqttConnState.DISCONNECTED)
    val state: StateFlow<MqttConnState> = _state.asStateFlow()

    private val _brokerHost = MutableStateFlow("broker.hivemq.com")
    val brokerHost: StateFlow<String> = _brokerHost.asStateFlow()

    private var connectionJob: Job? = null
    private var activeOut: OutputStream? = null
    private var activeSocket: SSLSocket? = null
    private var currentPairCode: String = "XYL-8492"
    private var onIncomingMessage: ((topic: String, payload: String) -> Unit)? = null

    private val brokers = listOf(
        "broker.hivemq.com" to 8883,
        "broker.emqx.io" to 8883
    )

    fun start(
        pairCode: String,
        onMessage: (topic: String, payload: String) -> Unit
    ) {
        val clean = XylorynWebRemote.normalizeCode(pairCode)
        onIncomingMessage = onMessage
        if (connectionJob?.isActive == true && clean == currentPairCode) return
        currentPairCode = clean
        restart()
    }

    fun restart() {
        connectionJob?.cancel()
        runCatching { activeSocket?.close() }
        activeOut = null
        activeSocket = null

        connectionJob = scope.launch {
            var brokerIdx = 0
            while (isActive) {
                val (host, port) = brokers[brokerIdx % brokers.size]
                brokerIdx++
                _brokerHost.value = host
                _state.value = MqttConnState.CONNECTING

                val ok = runCatching {
                    connectAndLoop(host, port, currentPairCode)
                }.isSuccess

                if (!ok && isActive) {
                    _state.value = MqttConnState.ERROR
                }
                activeOut = null
                runCatching { activeSocket?.close() }
                activeSocket = null
                delay(3500)
            }
        }
    }

    fun publish(topic: String, payload: String): Boolean {
        val out = activeOut ?: return false
        return runCatching {
            val packet = buildPublishPacket(topic, payload)
            synchronized(out) {
                out.write(packet)
                out.flush()
            }
            true
        }.getOrDefault(false)
    }

    fun publishAsync(topic: String, payload: String) {
        scope.launch {
            publish(topic, payload)
        }
    }

    private suspend fun connectAndLoop(host: String, port: Int, pairCode: String) {
        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val socket = (factory.createSocket() as SSLSocket).apply {
            soTimeout = 45000
            connect(InetSocketAddress(host, port), 7000)
            startHandshake()
        }
        activeSocket = socket
        val input = DataInputStream(socket.inputStream)
        val out = socket.outputStream
        activeOut = out

        val clientId = "xyl_app_${pairCode}_${System.currentTimeMillis() % 100000}"
        synchronized(out) {
            out.write(buildConnectPacket(clientId))
            out.flush()
        }

        // Expect CONNACK (0x20)
        val ackType = input.readUnsignedByte()
        val ackLen = readRemainingLength(input)
        val ackBody = ByteArray(ackLen)
        if (ackLen > 0) input.readFully(ackBody)
        if ((ackType and 0xF0) != 0x20 || ackBody.size < 2 || ackBody[1].toInt() != 0) {
            throw IllegalStateException("MQTT CONNACK failed")
        }

        // Subscribe to all XYLORYN V6.6.1 topics
        val topics = listOf(
            "xyloryn/v6/$pairCode/cmd",
            "xyloryn/v6/$pairCode/telemetry",
            "xyloryn/v6/$pairCode/messages",
            "xyloryn/v6/$pairCode/wallpapers",
            "xyloryn/v6/$pairCode/ping_res",
            "xyloryn/v6/ota"
        )
        synchronized(out) {
            out.write(buildSubscribePacket(packetIdCounter.getAndIncrement(), topics))
            out.flush()
        }
        _state.value = MqttConnState.CONNECTED

        val pingJob = scope.launch {
            while (isActive && !socket.isClosed) {
                delay(20000)
                val pingOk = runCatching {
                    synchronized(out) {
                        out.write(byteArrayOf(0xC0.toByte(), 0x00))
                        out.flush()
                    }
                    true
                }.getOrDefault(false)
                if (!pingOk) break
            }
        }

        try {
            while (!socket.isClosed) {
                val first = input.readUnsignedByte()
                val remLen = readRemainingLength(input)
                val body = ByteArray(remLen)
                if (remLen > 0) input.readFully(body)

                if ((first and 0xF0) == 0x30 && body.size >= 2) {
                    val topicLen = ((body[0].toInt() and 0xFF) shl 8) or (body[1].toInt() and 0xFF)
                    if (2 + topicLen <= body.size) {
                        val topic = String(body, 2, topicLen, Charsets.UTF_8)
                        val qos = (first ushr 1) and 0x03
                        val payloadOffset = 2 + topicLen + if (qos > 0) 2 else 0
                        if (payloadOffset <= body.size) {
                            val payload = String(body, payloadOffset, body.size - payloadOffset, Charsets.UTF_8)
                            onIncomingMessage?.invoke(topic, payload)
                        }
                    }
                }
            }
        } finally {
            pingJob.cancel()
        }
    }

    private fun readRemainingLength(input: DataInputStream): Int {
        var multiplier = 1
        var value = 0
        var encoded: Int
        do {
            encoded = input.readUnsignedByte()
            value += (encoded and 127) * multiplier
            multiplier *= 128
            if (multiplier > 128 * 128 * 128 * 128) throw IllegalStateException("Malformed MQTT length")
        } while ((encoded and 128) != 0)
        return value
    }

    private fun writeUtf8(out: ByteArrayOutputStream, text: String) {
        val bytes = text.toByteArray(Charsets.UTF_8)
        out.write((bytes.size ushr 8) and 0xFF)
        out.write(bytes.size and 0xFF)
        out.write(bytes)
    }

    private fun writeRemainingLength(out: ByteArrayOutputStream, len: Int) {
        var x = len
        do {
            var digit = x % 128
            x /= 128
            if (x > 0) digit = digit or 0x80
            out.write(digit)
        } while (x > 0)
    }

    private fun buildConnectPacket(clientId: String): ByteArray {
        val vh = ByteArrayOutputStream()
        writeUtf8(vh, "MQTT")
        vh.write(0x04) // MQTT 3.1.1
        vh.write(0x02) // Clean session
        vh.write(0x00)
        vh.write(30)   // Keepalive 30s
        writeUtf8(vh, clientId)
        val vhBytes = vh.toByteArray()

        val pkt = ByteArrayOutputStream()
        pkt.write(0x10)
        writeRemainingLength(pkt, vhBytes.size)
        pkt.write(vhBytes)
        return pkt.toByteArray()
    }

    private fun buildSubscribePacket(packetId: Int, topics: List<String>): ByteArray {
        val vh = ByteArrayOutputStream()
        vh.write((packetId ushr 8) and 0xFF)
        vh.write(packetId and 0xFF)
        topics.forEach { topic ->
            writeUtf8(vh, topic)
            vh.write(0x00) // QoS 0
        }
        val vhBytes = vh.toByteArray()

        val pkt = ByteArrayOutputStream()
        pkt.write(0x82)
        writeRemainingLength(pkt, vhBytes.size)
        pkt.write(vhBytes)
        return pkt.toByteArray()
    }

    private fun buildPublishPacket(topic: String, payload: String): ByteArray {
        val vh = ByteArrayOutputStream()
        writeUtf8(vh, topic)
        vh.write(payload.toByteArray(Charsets.UTF_8))
        val vhBytes = vh.toByteArray()

        val pkt = ByteArrayOutputStream()
        pkt.write(0x30)
        writeRemainingLength(pkt, vhBytes.size)
        pkt.write(vhBytes)
        return pkt.toByteArray()
    }
}
