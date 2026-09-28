package com.pulse.backend.external.nasa;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NasaFire {

    private Double latitude;
    private Double longitude;
    private Double brightness;

    @JsonProperty("acq_date")
    private String acqDate;

    @JsonProperty("acq_time")
    private String acqTime;

    private String satellite;
    private Double confidence;
}