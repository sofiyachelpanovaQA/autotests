package iteration1.api;

import api.generators.RandomModelGenerator;
import api.models.request_models.CreateUserRequestModel;
import api.models.request_models.LoginUserRequestModel;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import api.skelethon.Endpoint;
import api.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.steps.AdminSteps;

import static io.restassured.RestAssured.given;

public class LoginUserTest {

    @Test
    public void adminCanGenerateAthTokenTest() {
        LoginUserRequestModel userRequest = LoginUserRequestModel.builder()
                .username("admin")
                .password("admin")
                .build();

        new CrudRequester(
                RequestSpecs.unauthSpec(),
                Endpoint.LOGIN,
                ResponseSpecs.requestReturnsOK())
                .post(userRequest)
                .header("Authorization", Matchers.notNullValue());

    }

    @Test
    public void userCanGenerateAuthTokenTest() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();

        try {
            new CrudRequester(
                    RequestSpecs.unauthSpec(),
                    Endpoint.LOGIN,
                    ResponseSpecs.requestReturnsOK())
                    .post(LoginUserRequestModel.builder()
                            .username(user.getUsername())
                            .password(user.getPassword())
                            .build())
                    .header("Authorization", Matchers.notNullValue());
        } finally {
            AdminSteps.deleteUser(userId);
        }


    }
}