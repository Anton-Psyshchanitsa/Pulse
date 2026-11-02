# Bundled globe geography

These prototype overlays are derived from Natural Earth 1:50m data:

- Country boundaries: `ne_50m_admin_0_countries.zip`
- Populated places: `ne_50m_populated_places_simple.zip`
- Official data downloads: <https://www.naturalearthdata.com/downloads/50m-cultural-vectors/>
- Natural Earth terms: <https://www.naturalearthdata.com/about/terms-of-use/>

Natural Earth states that its raster and vector map data are public domain. The
bundled country file contains simplified boundary lines. The city file retains
places with a Natural Earth `pop_max` estimate of at least 1,000,000 people;
the globe labels the 35 largest entries to limit clutter. These generalized
boundaries and population estimates are illustrative, may be incomplete or
out of date, and are not an authoritative political or demographic reference.

The Android client uses the bundled country boundaries offline to fill in
missing event-country labels from event coordinates. Existing country values
from the event feed take precedence. Coordinates that do not fall inside a
bundled country boundary are labeled "International waters"; this fallback is
for display, not a geopolitical determination.

When a bundled major populated place is within 50 km of an event and its
country matches, the client displays that place and country. The Natural Earth
places dataset is generalized and limited to major cities, so smaller nearby
settlements are not guaranteed to appear; otherwise the country alone is shown.
