package com.pulse.backend.external.gdacs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GdacsGeometry {

    private String type;
    private List<Double> coordinates;
}
