package com.example.final_project.controller;

import com.example.final_project.domain.Role;
import com.example.final_project.entity.Member;
import com.example.final_project.security.ApiExceptionHandler;
import com.example.final_project.service.CustomerOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerOrderController.class)
@Import({CustomerOrderControllerTest.TestSecurity.class, ApiExceptionHandler.class})
class CustomerOrderControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CustomerOrderService customerOrderService;

  @MockitoBean(name = "jpaMappingContext")
  private JpaMetamodelMappingContext jpaMappingContext;

  @Test
  void createsOrderFromCheckoutPayload() throws Exception {
    mockMvc.perform(post("/api/orders")
            .with(authentication(authToken()))
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "customer": "Buyer",
                  "postcode": "12345",
                  "address": "Seoul detail",
                  "phone": "01012345678",
                  "email": "buyer@example.test",
                  "deliveryRequest": "Door",
                  "amount": 1,
                  "items": [{
                    "itemId": 10,
                    "colorId": 20,
                    "sizeId": 30,
                    "quantity": 2,
                    "price": 1
                  }]
                }
                """))
        .andExpect(status().isCreated());

    verify(customerOrderService).create(
        eq(1L),
        org.mockito.ArgumentMatchers.argThat(request ->
            "Buyer".equals(request.customer())
                && request.items().size() == 1
                && request.items().getFirst().quantity() == 2)
    );
  }

  @Test
  void rejectsInvalidQuantityBeforeService() throws Exception {
    mockMvc.perform(post("/api/orders")
            .with(authentication(authToken()))
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "customer": "Buyer",
                  "address": "Seoul",
                  "phone": "01012345678",
                  "items": [{
                    "itemId": 10,
                    "colorId": 20,
                    "sizeId": 30,
                    "quantity": 0
                  }]
                }
                """))
        .andExpect(status().isBadRequest());

    org.mockito.Mockito.verify(customerOrderService, org.mockito.Mockito.never())
        .create(eq(1L), any());
  }

  private UsernamePasswordAuthenticationToken authToken() {
    Member member = Member.builder()
        .id(1L)
        .username("member")
        .name("Member")
        .age(25)
        .role(Role.ROLE_USER)
        .build();
    return new UsernamePasswordAuthenticationToken(member, null, member.getAuthorities());
  }

  @TestConfiguration
  static class TestSecurity {
    @Bean
    SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
      return http
          .csrf(csrf -> csrf.disable())
          .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
          .build();
    }
  }
}
