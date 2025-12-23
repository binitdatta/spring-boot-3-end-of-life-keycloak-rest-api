package com.rollingstone.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EolProductResponse(Result result) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(List<Release> releases) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Release(
            String name,
            LocalDate releaseDate,
            Boolean isMaintained,
            Boolean isEol,
            LocalDate eolFrom,
            Latest latest
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Latest(
            String name,
            LocalDate date,
            String link
    ) {}
}
