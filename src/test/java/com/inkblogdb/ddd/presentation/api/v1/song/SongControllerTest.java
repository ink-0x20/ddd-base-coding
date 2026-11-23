package com.inkblogdb.ddd.presentation.api.v1.song;

import com.inkblogdb.ddd.application.query.song.GetSongModel;
import com.inkblogdb.ddd.application.query.song.SongQueryService;
import com.inkblogdb.ddd.domain.model.authentication.AuthenticationRepository;
import com.inkblogdb.ddd.presentation.api.v1.MvcTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SongController.class)
@Import({MvcTestConfig.class})
class SongControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private SongQueryService songQueryService;
  @MockitoBean
  private AuthenticationRepository authenticationRepository;

  @Test
  void 成功すること() throws Exception {
    // given
    LocalDateTime now = LocalDateTime.now();
    List<GetSongModel> model = List.of(new GetSongModel(
        "ec80784f-03fb-4fc7-9070-b08551402edf",
        "テスト楽曲名",
        1,
        2,
        3,
        4,
        0,
        "",
        0,
        now,
        1,
        now
    ));
    when(songQueryService.findAll(any())).thenReturn(model);

    //when & then
    try {
      String nowString = now.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));
      mockMvc.perform(get("/api/v1/songs")
              .header("Authorization", "Bearer test-token")
          )
          .andExpect(status().isOk())
          .andExpect(content().contentType(MediaType.APPLICATION_JSON))
          .andExpect(jsonPath("$[0].id").value("ec80784f-03fb-4fc7-9070-b08551402edf"))
          .andExpect(jsonPath("$[0].name").value("テスト楽曲名"))
          .andExpect(jsonPath("$[0].easyLevel").value(1))
          .andExpect(jsonPath("$[0].normalLevel").value(2))
          .andExpect(jsonPath("$[0].hardLevel").value(3))
          .andExpect(jsonPath("$[0].expertLevel").value(4))
          .andExpect(jsonPath("$[0].unlockType").value(0))
          .andExpect(jsonPath("$[0].unlockTargetId").value(""))
          .andExpect(jsonPath("$[0].unlockQuantity").value(0))
          .andExpect(jsonPath("$[0].releaseDateTime").value(nowString))
          .andExpect(jsonPath("$[0].unlockStatus").value(1))
          .andExpect(jsonPath("$[0].unlockedAt").value(nowString));
    } finally {
      SecurityContextHolder.clearContext();
    }
  }

  @Test
  void 何も取得できなくても成功すること() throws Exception {
    // given
    List<GetSongModel> model = Collections.emptyList();
    when(songQueryService.findAll(any())).thenReturn(model);

    //when & then
    try {
      mockMvc.perform(get("/api/v1/songs")
              .header("Authorization", "Bearer test-token")
          )
          .andExpect(status().isOk())
          .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    } finally {
      SecurityContextHolder.clearContext();
    }
  }

}
