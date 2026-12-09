package com.example

import com.example.data.OnlineKnowledgeService
import com.example.viewmodel.StudyViewModel
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.UnknownException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.EOFException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class OnlineErrorHandlingTest {

    private fun newUnknownException(cause: Throwable?): UnknownException =
        UnknownException::class.java
            .getConstructor(String::class.java, Throwable::class.java)
            .newInstance("Something unexpected happened.", cause)

    private fun newServerException(message: String, cause: Throwable? = null): ServerException =
        ServerException::class.java
            .getConstructor(String::class.java, Throwable::class.java)
            .newInstance(message, cause)

    private fun newInvalidApiKeyException(message: String): InvalidAPIKeyException =
        InvalidAPIKeyException::class.java
            .getConstructor(String::class.java, Throwable::class.java)
            .newInstance(message, null)

    @Test
    fun `UnknownException with transient stream or socket cause triggers model failover`() {
        val eofUnknown = newUnknownException(EOFException())
        val socketTimeoutUnknown = newUnknownException(SocketTimeoutException("Read timed out"))

        assertTrue(OnlineKnowledgeService.isTransientAiFailure(eofUnknown))
        assertTrue(OnlineKnowledgeService.isTransientAiFailure(socketTimeoutUnknown))
        assertFalse(OnlineKnowledgeService.isNetworkOrAuthBlocker(eofUnknown))
        assertFalse(OnlineKnowledgeService.isNetworkOrAuthBlocker(socketTimeoutUnknown))
    }

    @Test
    fun `Non-transient 400 and 403 App Check errors never fall back`() {
        val appCheckServer = newServerException("HTTP 403: Firebase App Check token invalid")
        val badRequestUnknown = newUnknownException(
            IllegalStateException("400 Invalid argument: thinking_budget"),
        )
        val invalidKey = newInvalidApiKeyException("API key not valid")

        assertFalse(OnlineKnowledgeService.isTransientAiFailure(appCheckServer))
        assertFalse(OnlineKnowledgeService.isTransientAiFailure(badRequestUnknown))
        assertFalse(OnlineKnowledgeService.isTransientAiFailure(invalidKey))
        assertTrue(OnlineKnowledgeService.isNetworkOrAuthBlocker(appCheckServer))
        assertTrue(OnlineKnowledgeService.isNetworkOrAuthBlocker(invalidKey))
    }

    @Test
    fun `Offline DNS and SSL causes are flagged as network blockers`() {
        val dnsUnknown = newUnknownException(UnknownHostException("Unable to resolve host"))
        val sslUnknown = newUnknownException(SSLException("Handshake failed"))

        assertTrue(OnlineKnowledgeService.isNetworkOrAuthBlocker(dnsUnknown))
        assertTrue(OnlineKnowledgeService.isNetworkOrAuthBlocker(sslUnknown))
    }

    @Test
    fun `formatNetworkError translates UnknownException variants into Vietnamese`() {
        val eofUnknown = newUnknownException(EOFException())
        val timeoutUnknown = newUnknownException(SocketTimeoutException())
        val dnsUnknown = newUnknownException(UnknownHostException("firebasevertexai.googleapis.com"))

        val eofMsg = StudyViewModel.formatNetworkError(eofUnknown)
        val timeoutMsg = StudyViewModel.formatNetworkError(timeoutUnknown)
        val dnsMsg = StudyViewModel.formatNetworkError(dnsUnknown)

        assertFalse(eofMsg.contains("Something unexpected happened", ignoreCase = true))
        assertTrue(eofMsg.contains("gián đoạn", ignoreCase = true))
        assertTrue(timeoutMsg.contains("quá thời gian", ignoreCase = true))
        assertTrue(dnsMsg.contains("DNS", ignoreCase = true) || dnsMsg.contains("mạng", ignoreCase = true))
    }
}
