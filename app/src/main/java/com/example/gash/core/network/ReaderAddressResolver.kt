package com.example.gash.core.network

import android.content.Context
import android.net.wifi.WifiManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.Inet4Address
import java.net.NetworkInterface
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReaderAddressResolver @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @Volatile
    private var lastWorkingHost: String? = null

    fun rememberWorking(host: String) {
        lastWorkingHost = host
    }

    fun candidateHosts(): List<String> {
        val base = subnetBase() ?: return listOfNotNull(lastWorkingHost)
        val candidates = HOST_OCTETS.map { "$base.$it" }
        val last = lastWorkingHost
        return if (last != null && last in candidates) {
            listOf(last) + candidates.filter { it != last }
        } else {
            candidates
        }
    }

    fun hostFor(lastOctet: Int): String? = subnetBase()?.let { "$it.$lastOctet" }

    private fun subnetBase(): String? {
        val ip = hotspotInterfaceAddress() ?: gatewayAddress() ?: return null
        val lastDot = ip.lastIndexOf('.')
        return if (lastDot > 0) ip.substring(0, lastDot) else null
    }

    private fun hotspotInterfaceAddress(): String? = try {
        val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .filter { nic ->
                nic.isUp && !nic.isLoopback &&
                        EXCLUDED_PREFIXES.none { nic.name.startsWith(it) } &&
                        PREFERRED_PREFIXES.any { nic.name.startsWith(it) }
            }
            .sortedBy { nic -> PREFERRED_PREFIXES.indexOfFirst { nic.name.startsWith(it) } }

        interfaces.firstNotNullOfOrNull { nic ->
            nic.interfaceAddresses
                .map { it.address }
                .firstOrNull { it is Inet4Address && it.isSiteLocalAddress }
                ?.hostAddress
        }
    } catch (_: Exception) {
        null
    }

    @Suppress("DEPRECATION")
    private fun gatewayAddress(): String? = try {
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val gateway = wifi?.dhcpInfo?.gateway ?: 0
        if (gateway == 0) null
        else "${gateway and 0xff}.${gateway shr 8 and 0xff}.${gateway shr 16 and 0xff}.${gateway shr 24 and 0xff}"
    } catch (_: Exception) {
        null
    }

    private companion object {
        val HOST_OCTETS = listOf(80, 146)
        val PREFERRED_PREFIXES = listOf("ap", "swlan", "softap", "wlan", "wl", "eth")
        val EXCLUDED_PREFIXES = listOf("rmnet", "ccmni", "pdp", "dummy", "tun", "v4-", "p2p")
    }
}
