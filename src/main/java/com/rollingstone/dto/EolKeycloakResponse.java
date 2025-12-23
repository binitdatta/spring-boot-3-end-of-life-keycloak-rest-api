package com.rollingstone.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EolKeycloakResponse(Result result) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(List<Release> releases) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Release(
            String name,             // e.g. "26.4"
            LocalDate releaseDate,   // e.g. 2025-09-30
            Boolean isMaintained,    // true/false
            Boolean isEol,           // true/false
            LocalDate eolFrom,       // EOL/support end date (null for active line)
            Latest latest            // e.g. 26.4.7, 2025-12-01
    ) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Latest(String name, LocalDate date, String link) { }
}
