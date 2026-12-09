package ru.practicum.explorewithme.endpointHit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.explorewithme.endpointHit.*;
import ru.practicum.explorewithme.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class EndpointHitServiceImpl implements EndpointHitService {
    private final EndpointHitRepository endpointHitRepository;

    @Transactional
    @Override
    public void saveHit(EndpointHitDto dto) {
        EndpointHit endpointHit = EndpointHitMapper.toEndpointHit(dto);
        if (dto.getTimestamp() == null) {
            endpointHit.setTimestamp(LocalDateTime.now());
        }
        EndpointHit saved = endpointHitRepository.save(endpointHit);
        log.info("Зафиксирована информация о запросе, id = {}", saved.getId());
    }

    @Override
    public List<ViewStats> getStats(LocalDateTime start, LocalDateTime end, List<String> uris, boolean uniqueIp) {
        if (start.isAfter(end)) {
            throw new ValidationException("Некорректный диапазон дат");
        }
        uris = uris == null || uris.isEmpty() ? null : uris;

        List<ViewStatsProjection> statsProjection;
        if (uris == null) {
            statsProjection = endpointHitRepository.getStatsWithoutUris(start, end, uniqueIp);
        } else {
            statsProjection = endpointHitRepository.getStatsWithUris(start, end, uris, uniqueIp);
        }
        return statsProjection.stream()
                .map(projection -> new ViewStats(
                        projection.getApp(),
                        projection.getUri(),
                        projection.getHits()
                ))
                .collect(Collectors.toList());
    }

}
