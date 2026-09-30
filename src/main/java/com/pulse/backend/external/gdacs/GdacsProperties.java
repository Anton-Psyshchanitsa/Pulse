package com.pulse.backend.external.gdacs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GdacsProperties {

    private String eventtype;
    private Long eventid;
    private String name;
    private String description;
    private String htmldescription;
    private String alertlevel;
    private String iscurrent;
    private String country;
    private String fromdate;
    private String todate;
    private GdacsUrl url;
}
