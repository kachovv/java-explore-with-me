package ru.practicum.explorewithme;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.explorewithme.endpointHit.EndpointHitController;
import ru.practicum.explorewithme.endpointHit.EndpointHitDto;
import ru.practicum.explorewithme.endpointHit.ViewStats;
import ru.practicum.explorewithme.endpointHit.service.EndpointHitService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EndpointHitController.class)
public class EndpointHitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EndpointHitService endpointHitService;

    @Test
    void shouldSaveHitAndReturnCreated() throws Exception {
        EndpointHitDto dto = new EndpointHitDto();
        dto.setApp("test-app");
        dto.setUri("/test");
        dto.setIp("127.0.0.1");
        dto.setTimestamp(LocalDateTime.now());

        mockMvc.perform(post("/hit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(endpointHitService).saveHit(any(EndpointHitDto.class));
    }

    @Test
    void shouldGetStats() throws Exception {
        LocalDateTime start = LocalDateTime.of(2026, 12, 06, 00, 00, 00);
        LocalDateTime end = LocalDateTime.of(2026, 12, 07, 00, 00, 00);
        List<String> uris = List.of("/test");
        boolean unique = false;

        List<ViewStats> statsResponse = List.of(
                new ViewStats("test-app", "/test", 3L)
        );

        when(endpointHitService.getStats(start, end, uris, unique)).thenReturn(statsResponse);

        mockMvc.perform(get("/stats")
                        .param("start", "2026-12-06 00:00:00")
                        .param("end", "2026-12-07 00:00:00")
                        .param("uris", "/test")
                        .param("unique", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].app").value("test-app"))
                .andExpect(jsonPath("$[0].uri").value("/test"))
                .andExpect(jsonPath("$[0].hits").value(3));

        verify(endpointHitService).getStats(start, end, uris, unique);
    }

    @Test
    void shouldGetStatsWithoutUris() throws Exception {
        LocalDateTime start = LocalDateTime.of(2026, 12, 06, 00, 00, 00);
        LocalDateTime end = LocalDateTime.of(2026, 12, 07, 00, 00, 00);
        List<ViewStats> statsResponse = List.of(new ViewStats("test-app", null, 3L));
        when(endpointHitService.getStats(start, end, null, false)).thenReturn(statsResponse);

        mockMvc.perform(get("/stats")
                        .param("start", "2026-12-06 00:00:00")
                        .param("end", "2026-12-07 00:00:00")
                        .param("unique", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].app").value("test-app"))
                .andExpect(jsonPath("$[0].hits").value(3));

        verify(endpointHitService).getStats(start, end, null, false);
    }
}
