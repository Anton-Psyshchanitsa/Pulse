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
