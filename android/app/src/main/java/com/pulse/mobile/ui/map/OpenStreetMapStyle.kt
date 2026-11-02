package com.pulse.mobile.ui.map

internal object OpenStreetMapStyle {
    const val JSON = """
        {
          "version": 8,
          "sources": {
            "openstreetmap": {
              "type": "raster",
              "tiles": ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
              "tileSize": 256,
              "minzoom": 0,
              "maxzoom": 19,
              "attribution": "© OpenStreetMap contributors"
            }
          },
          "layers": [
            {
              "id": "openstreetmap-raster",
              "type": "raster",
              "source": "openstreetmap"
            }
          ]
        }
    """
}

internal object OpenFreeMapStyle {
    const val URI = "https://tiles.openfreemap.org/styles/liberty"
    const val ATTRIBUTION =
        "© OpenStreetMap contributors · OpenFreeMap · © OpenMapTiles"
}
