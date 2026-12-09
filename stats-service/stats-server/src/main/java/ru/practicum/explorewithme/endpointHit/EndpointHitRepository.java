package ru.practicum.explorewithme.endpointHit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EndpointHitRepository extends JpaRepository<EndpointHit, Long> {

    @Query(value = "SELECT app, uri, CASE " +
            "WHEN :uniqueIp = true THEN COUNT(DISTINCT ip) ELSE COUNT(*) " +
            "END AS hits FROM endpoint_hits " +
            "WHERE timestamp BETWEEN :start AND :end " +
            "AND uri IN (:uris) " +
            "GROUP BY app, uri " +
            "ORDER BY hits DESC", nativeQuery = true)
    List<ViewStatsProjection> getStatsWithUris(@Param("start") LocalDateTime start,
                                               @Param("end") LocalDateTime end,
                                               @Param("uris") List<String> uris,
                                               @Param("uniqueIp") boolean uniqueIp);

    @Query(value = "SELECT app, uri, CASE " +
            "WHEN :uniqueIp = true THEN COUNT(DISTINCT ip) ELSE COUNT(*) " +
            "END AS hits FROM endpoint_hits " +
            "WHERE timestamp BETWEEN :start AND :end " +
            "GROUP BY app, uri " +
            "ORDER BY hits DESC", nativeQuery = true)
    List<ViewStatsProjection> getStatsWithoutUris(@Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end,
                                                  @Param("uniqueIp") boolean uniqueIp);
}