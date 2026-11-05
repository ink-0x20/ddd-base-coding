package com.inkblogdb.ddd.presentation.api.v1.authentication;

import com.inkblogdb.ddd.application.usecase.abort.not_found.UserNotFoundException;
import com.inkblogdb.ddd.application.usecase.authentication.LoginModel;
import com.inkblogdb.ddd.application.usecase.authentication.LoginUseCase;
import com.inkblogdb.ddd.domain.model.authentication.AuthenticationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthenticationController.class)
class AuthenticationControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private LoginUseCase loginUseCase;
  @MockitoBean
  private AuthenticationRepository authenticationRepository;

  @Test
  void 成功すること() throws Exception {
    // given
    LoginModel loginModel = new LoginModel("zzzzzzzz", "1234567890");
    String request = """
        {
          "userId": "ec80784f-03fb-4fc7-9070-b08551402edf"
        }
        """;
    when(loginUseCase.login(any())).thenReturn(loginModel);

    //when & then
    mockMvc.perform(post("/api/v1/auth/login")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.playerId").value("zzzzzzzz"))
        .andExpect(jsonPath("$.token").value("1234567890"));
  }

  @Test
  void ユーザーが存在しない場合404となること() throws Exception {
    // given
    String request = """
        {
          "userId": "ec80784f-03fb-4fc7-9070-b08551402edf"
        }
        """;
    when(loginUseCase.login(any())).thenThrow(UserNotFoundException.class);

    //when & then
    mockMvc.perform(post("/api/v1/auth/login")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isNotFound());
  }

  @Test
  void ユーザーIDの形式が35桁の場合400となること() throws Exception {
    // given
    String request = """
        {
          "userId": "ec80784f-03fb-4fc7-9070-b08551402ed"
        }
        """;

    //when & then
    mockMvc.perform(post("/api/v1/auth/login")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
  }

  @Test
  void ユーザーIDの形式が37桁の場合400となること() throws Exception {
    // given
    String request = """
        {
          "userId": "ec80784f-03fb-4fc7-9070-b08551402edf1"
        }
        """;

    //when & then
    mockMvc.perform(post("/api/v1/auth/login")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
  }

  @Test
  void ユーザーIDがnullの場合400となること() throws Exception {
    // given
    String request = """
        {
          "userId": null
        }
        """;

    //when & then
    mockMvc.perform(post("/api/v1/auth/login")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
  }

  @Test
  void リクエストが不正の場合400となること() throws Exception {
    //when & then
    mockMvc.perform(post("/api/v1/auth/login")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content("")
        )
        .andExpect(status().isBadRequest());
  }

}
