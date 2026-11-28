package com.inkblogdb.ddd.presentation.api.v1.user;

import com.inkblogdb.ddd.application.usecase.abort.ExistsUserException;
import com.inkblogdb.ddd.application.usecase.user.AddUserUseCase;
import com.inkblogdb.ddd.domain.model.authentication.AuthenticationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;
  @MockitoBean
  private AddUserUseCase addUserUseCase;
  @MockitoBean
  private AuthenticationRepository authenticationRepository;

  @Test
  void 成功すること() throws Exception {
    // given
    String request = """
        {
          "userId": "ec80784f-03fb-4fc7-9070-b08551402edf"
        }
        """;
    doNothing().when(addUserUseCase).addUser(any());

    //when & then
    mockMvc.perform(post("/api/v1/users/signup")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isCreated());
  }

  @Test
  void ユーザーが重複する場合400となること() throws Exception {
    // given
    String request = """
        {
          "userId": "ec80784f-03fb-4fc7-9070-b08551402edf"
        }
        """;
    doThrow(ExistsUserException.class).when(addUserUseCase).addUser(any());

    //when & then
    mockMvc.perform(post("/api/v1/users/signup")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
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
    mockMvc.perform(post("/api/v1/users/signup")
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
    mockMvc.perform(post("/api/v1/users/signup")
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
    mockMvc.perform(post("/api/v1/users/signup")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content(request)
        )
        .andExpect(status().isBadRequest());
  }

  @Test
  void リクエストが不正の場合400となること() throws Exception {
    //when & then
    mockMvc.perform(post("/api/v1/users/signup")
            .header("Authorization", "Bearer test-token")
            .contentType(MediaType.APPLICATION_JSON)
            .content("")
        )
        .andExpect(status().isBadRequest());
  }

}
