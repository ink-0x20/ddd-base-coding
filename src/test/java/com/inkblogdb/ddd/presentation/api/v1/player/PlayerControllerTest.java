package com.inkblogdb.ddd.presentation.api.v1.player;

import com.inkblogdb.ddd.application.usecase.abort.ExistsPlayerException;
import com.inkblogdb.ddd.application.usecase.abort.not_found.PlayerNotFoundException;
import com.inkblogdb.ddd.application.usecase.player.AddPlayerUseCase;
import com.inkblogdb.ddd.application.usecase.player.GetPlayerModel;
import com.inkblogdb.ddd.application.usecase.player.GetPlayerUseCase;
import com.inkblogdb.ddd.domain.model.authentication.AuthenticationRepository;
import com.inkblogdb.ddd.domain.model.player.PlayerId;
import com.inkblogdb.ddd.domain.model.song.SongId;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlayerController.class)
class PlayerControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private GetPlayerUseCase getPlayerUseCase;
  @MockitoBean
  private AddPlayerUseCase addPlayerUseCase;
  @MockitoBean
  private AuthenticationRepository authenticationRepository;

  @Nested
  class getPlayer {

    @Test
    void 成功すること() throws Exception {
      // given
      GetPlayerModel model = new GetPlayerModel("ec80784f-03fb-4fc7-9070-b08551402edf", "テストプレイヤー名");
      PlayerId playerId = PlayerId.generate();
      when(getPlayerUseCase.getPlayer(any())).thenReturn(model);
      when(authenticationRepository.validateToken(any())).thenReturn(true);
      when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

      //when & then
      mockMvc.perform(get("/api/v1/players/%s".formatted(playerId.value()))
              .header("Authorization", "Bearer test-token")
          )
          .andExpect(status().isOk())
          .andExpect(content().contentType(MediaType.APPLICATION_JSON))
          .andExpect(jsonPath("$.id").value("ec80784f-03fb-4fc7-9070-b08551402edf"))
          .andExpect(jsonPath("$.name").value("テストプレイヤー名"));
    }

    @Test
    void ユーザーが存在しない場合404となること() throws Exception {
      // given
      when(getPlayerUseCase.getPlayer(any())).thenThrow(PlayerNotFoundException.class);

      //when & then
      mockMvc.perform(post("/api/v1/auth/login")
              .header("Authorization", "Bearer test-token")
          )
          .andExpect(status().isNotFound());
    }

  }

  @Nested
  class addPlayer {

    @Test
    void 成功すること() throws Exception {
      // given
      String request = """
        {
          "name": "テストプレイヤー名"
        }
        """;
      PlayerId playerId = PlayerId.generate();
      doNothing().when(addPlayerUseCase).addPlayer(any());
      when(authenticationRepository.validateToken(any())).thenReturn(true);
      when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

      //when & then
      mockMvc.perform(post("/api/v1/players/%s".formatted(playerId.value()))
              .header("Authorization", "Bearer test-token")
              .contentType(MediaType.APPLICATION_JSON)
              .content(request)
          )
          .andExpect(status().isCreated());
    }

    @Test
    void プレイヤーが既に存在した場合400となること() throws Exception {
      // given
      String request = """
        {
          "name": "テストプレイヤー名"
        }
        """;
      PlayerId playerId = PlayerId.generate();
      doThrow(ExistsPlayerException.class).when(addPlayerUseCase).addPlayer(any());
      when(authenticationRepository.validateToken(any())).thenReturn(true);
      when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

      //when & then
      mockMvc.perform(post("/api/v1/players/%s".formatted(playerId.value()))
              .header("Authorization", "Bearer test-token")
              .contentType(MediaType.APPLICATION_JSON)
              .content(request)
          )
          .andExpect(status().isBadRequest());
    }

    @Test
    void プレイヤー名の形式が31桁の場合400となること() throws Exception {
      // given
      String request = """
        {
          "name": "1234567890123456789012345678901"
        }
        """;
      PlayerId playerId = PlayerId.generate();
      SongId songId = SongId.generate();
      doNothing().when(addPlayerUseCase).addPlayer(any());
      when(authenticationRepository.validateToken(any())).thenReturn(true);
      when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

      //when & then
      mockMvc.perform(post("/api/v1/players/%s".formatted(playerId.value()))
              .header("Authorization", "Bearer test-token")
              .contentType(MediaType.APPLICATION_JSON)
              .content(request)
          )
          .andExpect(status().isBadRequest());
    }

    @Test
    void プレイヤー名が空の場合400となること() throws Exception {
      // given
      String request = """
        {
          "name": ""
        }
        """;
      PlayerId playerId = PlayerId.generate();
      doNothing().when(addPlayerUseCase).addPlayer(any());
      when(authenticationRepository.validateToken(any())).thenReturn(true);
      when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

      //when & then
      mockMvc.perform(post("/api/v1/players/%s".formatted(playerId.value()))
              .header("Authorization", "Bearer test-token")
              .contentType(MediaType.APPLICATION_JSON)
              .content(request)
          )
          .andExpect(status().isBadRequest());
    }

    @Test
    void プレイヤー名がnullの場合400となること() throws Exception {
      // given
      String request = """
        {
          "name": null
        }
        """;
      PlayerId playerId = PlayerId.generate();
      doNothing().when(addPlayerUseCase).addPlayer(any());
      when(authenticationRepository.validateToken(any())).thenReturn(true);
      when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

      //when & then
      mockMvc.perform(post("/api/v1/players/%s".formatted(playerId.value()))
              .header("Authorization", "Bearer test-token")
              .contentType(MediaType.APPLICATION_JSON)
              .content(request)
          )
          .andExpect(status().isBadRequest());
    }

    @Test
    void リクエストが不正の場合400となること() throws Exception {
      // given
      PlayerId playerId = PlayerId.generate();
      when(authenticationRepository.validateToken(any())).thenReturn(true);
      when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

      //when & then
      mockMvc.perform(post("/api/v1/players/%s".formatted(playerId.value()))
              .header("Authorization", "Bearer test-token")
              .contentType(MediaType.APPLICATION_JSON)
              .content("")
          )
          .andExpect(status().isBadRequest());
    }

  }

}
