package com.pulse.mobile.ui.map

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenStreetMapStyleTest {
    @Test
    fun usesOpenStreetMapRasterTilesWithAttribution() {
        val style = JsonParser.parseString(OpenStreetMapStyle.JSON).asJsonObject
        val source = style.getAsJsonObject("sources").getAsJsonObject("openstreetmap")

        assertEquals("raster", source.get("type").asString)
        assertEquals(
            "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
            source.getAsJsonArray("tiles")[0].asString
        )
        assertTrue(source.get("attribution").asString.contains("OpenStreetMap contributors"))
        assertEquals(256, source.get("tileSize").asInt)
    }
}
