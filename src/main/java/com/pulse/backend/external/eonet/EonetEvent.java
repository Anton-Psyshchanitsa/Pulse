package com.pulse.backend.external.eonet;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EonetEvent {

    private String id;
    private String title;
    private String description;
    private String link;
    private String date;
    private List<EonetCategory> categories = new ArrayList<>();
}
