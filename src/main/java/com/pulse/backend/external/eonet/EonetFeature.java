package com.pulse.backend.external.eonet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EonetFeature {

    private String type;
    private EonetEvent properties;
    private EonetGeometry geometry;
}