package com.pulse.backend.external.gdacs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GdacsResponse {

    private List<GdacsFeature> features = new ArrayList<>();
}
