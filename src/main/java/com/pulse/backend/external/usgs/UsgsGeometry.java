package com.pulse.backend.external.usgs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsgsGeometry {

    private String type;
    private List<Double> coordinates;
}