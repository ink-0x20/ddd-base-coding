package com.inkblogdb.ddd.presentation.api.v1.player.song;

import com.inkblogdb.ddd.application.usecase.abort.FailedPlayerSongUnlockException;
import com.inkblogdb.ddd.application.usecase.player.song.UnlockSongUseCase;
import com.inkblogdb.ddd.domain.model.authentication.AuthenticationRepository;
import com.inkblogdb.ddd.domain.model.player.PlayerId;
import com.inkblogdb.ddd.domain.model.song.SongId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerSongController.class)
class PlayerSongControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private UnlockSongUseCase unlockSongUseCase;
  @MockitoBean
  private AuthenticationRepository authenticationRepository;

  @Test
  void 成功すること() throws Exception {
    // given
    String request = """
        {
          "action": "UNLOCK_BY_TICKET"
        }
        """;
    PlayerId playerId = PlayerId.generate();
    SongId songId = SongId.generate();
    doNothing().when(unlockSongUseCase).unlock(any());
    when(authenticationRepository.validateToken(any())).thenReturn(true);
    when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

    //when & then
    mockMvc.perform(post("/api/v1/players/%s/songs/%s".formatted(playerId.value(), songId.value()))
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isCreated());
  }

  @Test
  void 楽曲解放に失敗した場合400となること() throws Exception {
    // given
    String request = """
        {
          "action": "UNLOCK_BY_TICKET"
        }
        """;
    PlayerId playerId = PlayerId.generate();
    SongId songId = SongId.generate();
    doThrow(FailedPlayerSongUnlockException.class).when(unlockSongUseCase).unlock(any());
    when(authenticationRepository.validateToken(any())).thenReturn(true);
    when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

    //when & then
    mockMvc.perform(post("/api/v1/players/%s/songs/%s".formatted(playerId.value(), songId.value()))
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
  }

  @Test
  void 操作の形式が31桁の場合400となること() throws Exception {
    // given
    String request = """
        {
          "action": "1234567890123456789012345678901"
        }
        """;
    PlayerId playerId = PlayerId.generate();
    SongId songId = SongId.generate();
    doNothing().when(unlockSongUseCase).unlock(any());
    when(authenticationRepository.validateToken(any())).thenReturn(true);
    when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

    //when & then
    mockMvc.perform(post("/api/v1/players/%s/songs/%s".formatted(playerId.value(), songId.value()))
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
  }

  @Test
  void 操作が空の場合400となること() throws Exception {
    // given
    String request = """
        {
          "action": ""
        }
        """;
    PlayerId playerId = PlayerId.generate();
    SongId songId = SongId.generate();
    doNothing().when(unlockSongUseCase).unlock(any());
    when(authenticationRepository.validateToken(any())).thenReturn(true);
    when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

    //when & then
    mockMvc.perform(post("/api/v1/players/%s/songs/%s".formatted(playerId.value(), songId.value()))
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
  }

  @Test
  void 操作がnullの場合400となること() throws Exception {
    // given
    String request = """
        {
          "action": null
        }
        """;
    PlayerId playerId = PlayerId.generate();
    SongId songId = SongId.generate();
    doNothing().when(unlockSongUseCase).unlock(any());
    when(authenticationRepository.validateToken(any())).thenReturn(true);
    when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

    //when & then
    mockMvc.perform(post("/api/v1/players/%s/songs/%s".formatted(playerId.value(), songId.value()))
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
    SongId songId = SongId.generate();
    when(authenticationRepository.validateToken(any())).thenReturn(true);
    when(authenticationRepository.extractPlayerId(any())).thenReturn(playerId);

    //when & then
    mockMvc.perform(post("/api/v1/players/%s/songs/%s".formatted(playerId.value(), songId.value()))
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content("")
        )
        .andExpect(status().isBadRequest());
  }

}
