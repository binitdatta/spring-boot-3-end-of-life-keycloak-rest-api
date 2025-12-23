package com.rollingstone.services;


import com.rollingstone.dto.EolProductResponse;
import com.rollingstone.dto.ProductLifecycleResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class EolLifecycleService {

    private final WebClient eolWebClient;
    private final String apiTemplate; // e.g. "/api/v1/products/{product}/"

    public EolLifecycleService(
            WebClient eolWebClient,
            @Value("${eol.api-template:/api/v1/products/{product}/}") String apiTemplate
    ) {
        this.eolWebClient = eolWebClient;
        this.apiTemplate = apiTemplate;
    }

    public ProductLifecycleResponse fetchLifecycle(String product, int inactiveCount) {
        if (inactiveCount <= 0) inactiveCount = 2;

        EolProductResponse payload = eolWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(apiTemplate)
                        .build(product))
                .retrieve()
                .bodyToMono(EolProductResponse.class)
                .block();

        if (payload == null || payload.result() == null || payload.result().releases() == null) {
            throw new IllegalStateException("Invalid response from endoflife.date for product=" + product);
        }

        List<EolProductResponse.Release> releases = payload.result().releases();

        EolProductResponse.Release active = releases.stream()
                .filter(r -> Boolean.TRUE.equals(r.isMaintained()))
                .max(Comparator.comparing(EolProductResponse.Release::releaseDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow(() -> new IllegalStateException("No maintained release line found for product=" + product));

        Comparator<EolProductResponse.Release> inactiveOrder =
                Comparator.comparing(EolProductResponse.Release::eolFrom,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(EolProductResponse.Release::releaseDate,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed();

        List<EolProductResponse.Release> inactive = releases.stream()
                .filter(r -> !Boolean.TRUE.equals(r.isMaintained()))
                .sorted(inactiveOrder)
                .limit(inactiveCount)
                .toList();

        return new ProductLifecycleResponse(
                product,
                toLine(active),
                inactive.stream().map(this::toLine).toList(),
                "endoflife.date:" + apiTemplate.replace("{product}", product)
        );
    }

    private ProductLifecycleResponse.VersionLine toLine(EolProductResponse.Release r) {
        LocalDate releaseDate = r.releaseDate();
        LocalDate supportEnd = r.eolFrom();
        Long activeSupportDays = computeActiveSupportDays(releaseDate, supportEnd);

        String latestPatch = (r.latest() != null ? r.latest().name() : null);
        LocalDate latestPatchDate = (r.latest() != null ? r.latest().date() : null);

        return new ProductLifecycleResponse.VersionLine(
                r.name(),
                releaseDate,
                supportEnd,
                activeSupportDays,
                latestPatch,
                latestPatchDate
        );
    }

    private Long computeActiveSupportDays(LocalDate releaseDate, LocalDate supportEndDate) {
        if (releaseDate == null) return null;

        LocalDate end = (supportEndDate != null) ? supportEndDate : LocalDate.now();

        if (end.isBefore(releaseDate)) return 0L;

        return ChronoUnit.DAYS.between(releaseDate, end);
    }
}

