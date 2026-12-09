package ru.practicum.explorewithme.client;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import ru.practicum.explorewithme.endpointHit.EndpointHitDto;
import ru.practicum.explorewithme.endpointHit.ViewStats;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class StatsClient {
    private final RestTemplate rest;
    private final String serverUrl;

    public StatsClient(String serverUrl) {
        this.rest = new RestTemplate();
        this.serverUrl = serverUrl;
    }

    public void hit(EndpointHitDto endpointHitDto) {
        rest.postForEntity(
                serverUrl + "/hit",
                endpointHitDto,
                Void.class
        );
    }

    public List<ViewStats> getStats(LocalDateTime start, LocalDateTime end, List<String> uris, boolean unique) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(serverUrl + "/stats");
        builder.queryParam("start", start.format(formatter));
        builder.queryParam("end", end.format(formatter));
        builder.queryParam("unique", unique);

        if (uris != null && !uris.isEmpty()) {
            uris.forEach(uri -> builder.queryParam("uris", uri));
        }
        URI requestUri = builder.build()
                .encode()
                .toUri();

        ViewStats[] response = rest.getForObject(requestUri, ViewStats[].class);
        return response == null ? Collections.emptyList() : Arrays.asList(response);
    }
}
