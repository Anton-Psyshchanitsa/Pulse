package com.pulse.backend.geo;

import com.fasterxml.jackson.databind.JsonNode;

public final class CoordinateParser {

    private CoordinateParser() {
    }

    public static double[] lonLat(JsonNode coordinates) {
        if (coordinates == null || coordinates.isNull() || !coordinates.isArray() || coordinates.isEmpty()) {
            return null;
        }
        if (coordinates.get(0).isNumber() && coordinates.size() >= 2) {
            return new double[]{coordinates.get(0).asDouble(), coordinates.get(1).asDouble()};
        }
        JsonNode node = coordinates;
        int depth = 0;
        while (node.isArray() && !node.isEmpty() && node.get(0).isArray() && depth++ < 6) {
            node = node.get(0);
        }
        if (node.isArray() && node.size() >= 2 && node.get(0).isNumber()) {
            return new double[]{node.get(0).asDouble(), node.get(1).asDouble()};
        }
        return null;
    }
}
