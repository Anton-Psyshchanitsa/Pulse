package com.pulse.backend.external.eonet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EonetResponse {

    private List<EonetFeature> features = new ArrayList<>();
}
