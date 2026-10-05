package com.pulse.backend.external.gdacs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GdacsUrl {

    private String report;
}
