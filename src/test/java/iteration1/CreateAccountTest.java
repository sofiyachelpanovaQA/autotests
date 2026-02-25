package iteration1;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import models.CreateUserRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import requests.AdminCreateUserRequest;
import specs.RequestSpecs;
import specs.ResponseSpecs;

import java.util.List;

public class CreateAccountTest {

        @Test
        public void userCanCreateAccountTest() {
            CreateUserRequest userRequest = CreateUserRequest.builder()
                    .username("kate2000111")
                    .password("Kate2000#")
                    .build();

            // создание пользователя
            new AdminCreateUserRequest(
                    RequestSpecs.adminSpec(),
                    ResponseSpecs.entityWasCreated())
                    .post(userRequest);
        }
    }


