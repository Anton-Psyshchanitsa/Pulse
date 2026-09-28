package com.pulse.backend.external.usgs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsgsProperties {

    private Double mag;
    private String place;
    private Long time;
    private String title;
    private String url;
    private String type;
}