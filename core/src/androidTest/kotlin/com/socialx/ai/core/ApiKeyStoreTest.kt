package com.socialx.ai.core

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.socialx.ai.core.security.ApiKeyStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApiKeyStoreTest {
    @Test fun savesReadsClears() = runBlocking {
        val store = ApiKeyStore(InstrumentationRegistry.getInstrumentation().targetContext)
        store.save("test", "not-a-real-key")
        assertEquals("not-a-real-key", store.read("test"))
        store.clear()
        assertNull(store.read("test"))
    }
}
