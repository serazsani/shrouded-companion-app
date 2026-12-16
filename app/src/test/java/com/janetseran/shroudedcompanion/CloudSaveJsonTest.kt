package com.janetseran.shroudedcompanion

import com.janetseran.shroudedcompanion.data.cloud.CloudSaveMetadata
import org.junit.Assert.assertEquals
import org.junit.Test

class CloudSaveJsonTest {

    @Test
    fun testCloudSaveMetadataFormatting() {
        val metadata = CloudSaveMetadata(
            fileId = "file_123",
            modifiedTimeMillis = 1700000000000L,
            sizeBytes = 2048L
        )

        assertEquals("file_123", metadata.fileId)
        assertEquals(2048L, metadata.sizeBytes)
        assertTrue(metadata.getFormattedModifiedTime().isNotEmpty())
    }
}
