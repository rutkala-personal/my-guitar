package com.myguitar.app

import org.junit.Assert.assertEquals
import org.junit.Test

class PluginFilesTest {
    @Test
    fun descriptionPointsAtTheInstalledLibrary() {
        assertEquals(
            "lv2:binary <file:///data/app/x==/lib/arm64/libgx_blueamp.so> ; rdfs:seeAlso <gx_blueamp.ttl> .",
            PluginFiles.pointTo(
                "/data/app/x==/lib/arm64",
                "lv2:binary <gx_blueamp.so> ; rdfs:seeAlso <gx_blueamp.ttl> .",
            ),
        )
    }
}
