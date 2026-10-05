package com.pulse.backend.external.eonet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EonetCategory {

    private String id;
    private String title;
}
