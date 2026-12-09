package ru.practicum.explorewithme.endpointHit.service;

import ru.practicum.explorewithme.endpointHit.EndpointHitDto;
import ru.practicum.explorewithme.endpointHit.ViewStats;

import java.time.LocalDateTime;
import java.util.List;

public interface EndpointHitService {
    void saveHit(EndpointHitDto dto);

    List<ViewStats> getStats(LocalDateTime start, LocalDateTime end, List<String> uris, boolean uniqueIp);
}
