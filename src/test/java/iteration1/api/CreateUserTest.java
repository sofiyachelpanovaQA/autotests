package iteration1.api;

import api.dao.UserDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.InvalidPasswordType;
import api.generators.InvalidUsernameType;
import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.CreateUserResponseModel;
import api.models.response_models.UsersResponseModel;
import api.steps.DataBaseSteps;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.skelethon.Endpoint;
import api.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.steps.AdminSteps;

import java.util.stream.Stream;


public class CreateUserTest extends BaseTest {

    @Test
    public void adminCanCreateUserWithCorrectData() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        CreateUserResponseModel createUserResponse = createUser(user);
        softly.assertThat(createUserResponse)
                .usingRecursiveComparison()
                .ignoringFields("id", "password", "name", "accounts")
                .isEqualTo(user);

        softly.assertThat(createUserResponse.getPassword()).isNotEqualTo(user.getPassword());
        softly.assertThat(createUserResponse.getId()).isNotNull();
        softly.assertThat(createUserResponse.getAccounts()).isEmpty();

        UsersResponseModel[] users = AdminSteps.getUsers();

        softly.assertThat(users).extracting(UsersResponseModel::getId).contains(createUserResponse.getId());

        UserDao userDao = DataBaseSteps.getUserByUsername(user.getUsername());
        DaoAndModelAssertions.assertThat(createUserResponse, userDao).match();
    }


    public static Stream<Arguments> usernameInvalidData() {
        return Stream.of(
                Arguments.of(RandomData.getInvalidUsername(InvalidUsernameType.BLANK), InvalidUsernameType.BLANK),
                Arguments.of(RandomData.getInvalidUsername(InvalidUsernameType.TOO_SHORT), InvalidUsernameType.TOO_SHORT),
                Arguments.of(RandomData.getInvalidUsername(InvalidUsernameType.TOO_LONG), InvalidUsernameType.TOO_LONG),
                Arguments.of(RandomData.getInvalidUsername(InvalidUsernameType.INVALID_SYMBOL), InvalidUsernameType.INVALID_SYMBOL),
                Arguments.of(RandomData.getInvalidUsername(InvalidUsernameType.WITH_SPACES), InvalidUsernameType.WITH_SPACES)
        );
    }

    @MethodSource("usernameInvalidData")
    @ParameterizedTest
    public void adminCanNotCreateUserWithInvalidUsername(String username, InvalidUsernameType type) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        user.setUsername(username);

        new CrudRequester(
                RequestSpecs.adminSpec(),
                Endpoint.ADMIN_CREATE_USER,
                ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectUsername(type))
                .post(user);

        UsersResponseModel[] users = AdminSteps.getUsers();
        softly.assertThat(users).extracting(UsersResponseModel::getUsername).doesNotContain(user.getUsername());

        UserDao userDao = DataBaseSteps.getUserByUsername(user.getUsername());
        softly.assertThat(userDao).isNull();
    }

    public static Stream<Arguments> passwordInvalidData() {
        return Stream.of(
                Arguments.of(RandomData.getInvalidPassword(InvalidPasswordType.NO_DIGIT)),
                Arguments.of(RandomData.getInvalidPassword(InvalidPasswordType.NO_LOWERCASE)),
                Arguments.of(RandomData.getInvalidPassword(InvalidPasswordType.NO_SPECIAL)),
                Arguments.of(RandomData.getInvalidPassword(InvalidPasswordType.NO_UPPERCASE)),
                Arguments.of(RandomData.getInvalidPassword(InvalidPasswordType.NO_LOWERCASE)),
                Arguments.of(RandomData.getInvalidPassword(InvalidPasswordType.WITH_SPACES)),
                Arguments.of(RandomData.getInvalidPassword(InvalidPasswordType.BLANK))
        );
    }

    @MethodSource("passwordInvalidData")
    @ParameterizedTest
    public void adminCanNotCreateUserWithInvalidPassword(String password) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        user.setPassword(password);

        new CrudRequester(
                RequestSpecs.adminSpec(),
                Endpoint.ADMIN_CREATE_USER,
                ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectPassword())
                .post(user);

        UsersResponseModel[] users = AdminSteps.getUsers();
        softly.assertThat(users).extracting(UsersResponseModel::getUsername).doesNotContain(user.getUsername());

        UserDao userDao = DataBaseSteps.getUserByUsername(user.getUsername());
        softly.assertThat(userDao).isNull();
    }
}
