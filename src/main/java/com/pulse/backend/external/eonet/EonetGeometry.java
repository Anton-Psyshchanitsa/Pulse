package com.pulse.backend.external.eonet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EonetGeometry {

    private String type;
    private JsonNode coordinates;
}
