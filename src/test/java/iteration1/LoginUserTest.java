package iteration1;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import models.LoginUserRequest;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import requests.AdminLoginUserRequest;
import specs.RequestSpecs;
import specs.ResponseSpecs;

import java.net.http.HttpClient;
import java.util.List;

import static io.restassured.RestAssured.given;

public class LoginUserTest {

    @Test
    public void adminCanGenerateAthTokenTest() {
        LoginUserRequest userRequest = LoginUserRequest.builder()
                .username("admin")
                .password("admin")
                .build();

        new AdminLoginUserRequest(RequestSpecs.unauthSpec(),
                ResponseSpecs.requestReturnsOK())
                .post(userRequest);

    }

}