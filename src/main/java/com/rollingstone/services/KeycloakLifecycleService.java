package com.rollingstone.services;

import com.rollingstone.dto.EolKeycloakResponse;
import com.rollingstone.dto.KeycloakLifecycleResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.time.temporal.ChronoUnit;

@Service
public class KeycloakLifecycleService {

    private final WebClient eolWebClient;
    private final String productPath;

    public KeycloakLifecycleService(
            WebClient eolWebClient,
            @Value("${eol.product-path}") String productPath
    ) {
        this.eolWebClient = eolWebClient;
        this.productPath = productPath;
    }

    public KeycloakLifecycleResponse fetchLifecycle() {
        EolKeycloakResponse payload = eolWebClient.get()
                .uri(productPath)
                .retrieve()
                .bodyToMono(EolKeycloakResponse.class)
                .block();

        if (payload == null || payload.result() == null || payload.result().releases() == null) {
            throw new IllegalStateException("Invalid response from endoflife.date");
        }

        List<EolKeycloakResponse.Release> releases = payload.result().releases();

        // Active = maintained line (if multiple, pick newest by releaseDate)
        EolKeycloakResponse.Release active = releases.stream()
                .filter(r -> Boolean.TRUE.equals(r.isMaintained()))
                .max(Comparator.comparing(EolKeycloakResponse.Release::releaseDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow(() -> new IllegalStateException("No maintained release line found"));

        // Inactive = not maintained; pick two most recent by EOL date then release date
        Comparator<EolKeycloakResponse.Release> inactiveOrder =
                Comparator.comparing(EolKeycloakResponse.Release::eolFrom,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(EolKeycloakResponse.Release::releaseDate,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed();

        List<EolKeycloakResponse.Release> lastTwoInactive = releases.stream()
                .filter(r -> !Boolean.TRUE.equals(r.isMaintained()))
                .sorted(inactiveOrder)
                .limit(2)
                .toList();

        return new KeycloakLifecycleResponse(
                toLine(active),
                lastTwoInactive.stream().map(this::toLine).toList(),
                "endoflife.date:/api/v1/products/keycloak/"
        );
    }

    private KeycloakLifecycleResponse.VersionLine toLine(EolKeycloakResponse.Release r) {
        String latestPatch = (r.latest() != null ? r.latest().name() : null);
        LocalDate latestPatchDate = (r.latest() != null ? r.latest().date() : null);

        Long activeSupportDays = computeActiveSupportDays(r.releaseDate(), r.eolFrom());

        return new KeycloakLifecycleResponse.VersionLine(
                r.name(),          // releaseLine
                r.releaseDate(),
                r.eolFrom(),       // supportEndDate
                activeSupportDays,
                latestPatch,
                latestPatchDate
        );
    }

    private Long computeActiveSupportDays(LocalDate releaseDate, LocalDate supportEndDate) {
        if (releaseDate == null) {
            return null;
        }

        LocalDate end = (supportEndDate != null) ? supportEndDate : LocalDate.now();

        if (end.isBefore(releaseDate)) {
            return 0L; // defensive guard
        }

        return ChronoUnit.DAYS.between(releaseDate, end);
    }
}
