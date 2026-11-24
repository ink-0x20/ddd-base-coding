package com.inkblogdb.ddd.presentation.api.v1.story;

import com.inkblogdb.ddd.application.query.story.main.GetMainStoryModel;
import com.inkblogdb.ddd.application.query.story.main.MainStoryQueryService;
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

@WebMvcTest(MainStoryController.class)
@Import({MvcTestConfig.class})
class MainStoryControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private MainStoryQueryService mainStoryQueryService;
  @MockitoBean
  private AuthenticationRepository authenticationRepository;

  @Test
  void 成功すること() throws Exception {
    // given
    LocalDateTime now = LocalDateTime.now();
    List<GetMainStoryModel> model = List.of(new GetMainStoryModel(
        "ec80784f-03fb-4fc7-9070-b08551402edf",
        "テストメインストーリー名",
        1,
        2,
        now
    ));
    when(mainStoryQueryService.findAll(any())).thenReturn(model);

    //when & then
    try {
      String nowString = now.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));
      mockMvc.perform(get("/api/v1/stories/main")
              .header("Authorization", "Bearer test-token")
          )
          .andExpect(status().isOk())
          .andExpect(content().contentType(MediaType.APPLICATION_JSON))
          .andExpect(jsonPath("$[0].id").value("ec80784f-03fb-4fc7-9070-b08551402edf"))
          .andExpect(jsonPath("$[0].name").value("テストメインストーリー名"))
          .andExpect(jsonPath("$[0].chapter").value(1))
          .andExpect(jsonPath("$[0].episode").value(2))
          .andExpect(jsonPath("$[0].readAt").value(nowString));
    } finally {
      SecurityContextHolder.clearContext();
    }
  }

  @Test
  void 何も取得できなくても成功すること() throws Exception {
    // given
    List<GetMainStoryModel> model = Collections.emptyList();
    when(mainStoryQueryService.findAll(any())).thenReturn(model);

    //when & then
    try {
      mockMvc.perform(get("/api/v1/stories/main")
              .header("Authorization", "Bearer test-token")
          )
          .andExpect(status().isOk())
          .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    } finally {
      SecurityContextHolder.clearContext();
    }
  }

}
