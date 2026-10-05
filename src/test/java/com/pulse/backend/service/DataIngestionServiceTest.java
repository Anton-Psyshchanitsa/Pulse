package com.pulse.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pulse.backend.external.eonet.EonetFeature;
import com.pulse.backend.external.eonet.EonetResponse;
import com.pulse.backend.geo.CoordinateParser;
import com.pulse.backend.model.EventType;
import com.pulse.backend.external.nasa.NasaFire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DataIngestionServiceTest {

    @Test
    void mapsGdacsVolcanoEventsToHumanitarian() {
        assertEquals(EventType.HUMANITARIAN, DataIngestionService.mapGdacsType("VO"));
    }

    @Test
    void deserializesEonetGeoJsonFeatures() throws Exception {
        String payload = """
                {"type":"FeatureCollection","features":[{"type":"Feature","properties":{"id":"EONET_1","title":"Tropical Storm","date":"2026-09-28T15:00:00Z","categories":[{"id":"severeStorms","title":"Severe Storms"}]},"geometry":{"type":"Point","coordinates":[-50.4,36.6]}}]}
                """;

        EonetResponse response = new ObjectMapper().readValue(payload, EonetResponse.class);
        EonetFeature feature = response.getFeatures().get(0);

        assertEquals("EONET_1", feature.getProperties().getId());
        assertArrayEquals(new double[]{-50.4, 36.6}, CoordinateParser.lonLat(feature.getGeometry().getCoordinates()));
    }

    @Test
    void keepsNearbyNasaDetectionsDistinct() {
        NasaFire first = fireAt(10.12341);
        NasaFire second = fireAt(10.12349);

        assertNotEquals(DataIngestionService.fireSourceEventId(first), DataIngestionService.fireSourceEventId(second));
    }

    private static NasaFire fireAt(double latitude) {
        NasaFire fire = new NasaFire();
        fire.setLatitude(latitude);
        fire.setLongitude(20.0);
        fire.setAcqDate("2026-09-30");
        fire.setAcqTime("0338");
        fire.setSatellite("N");
        return fire;
    }
}