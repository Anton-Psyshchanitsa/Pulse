package com.pulse.backend.external.usgs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsgsFeature {

    private String id;
    private UsgsProperties properties;
    private UsgsGeometry geometry;
}