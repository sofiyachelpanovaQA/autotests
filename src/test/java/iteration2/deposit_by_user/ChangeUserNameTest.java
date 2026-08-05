package iteration2.deposit_by_user;

import generators.InvalidNameType;
import generators.InvalidUsernameType;
import generators.RandomData;
import generators.RandomModelGenerator;
import iteration1.BaseTest;
import models.request_models.CreateUserRequestModel;
import models.request_models.UpdateProfileRequestModel;
import models.response_models.UpdateProfileResponseModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import steps.AdminSteps;
import steps.UserSteps;

import java.util.stream.Stream;

public class ChangeUserNameTest extends BaseTest {

    @Test
    public void userCanChangeProfile() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        UpdateProfileRequestModel request = RandomModelGenerator.generate(UpdateProfileRequestModel.class);
        try {
            UserSteps.updateProfile(user, request);

            softly.assertThat(UserSteps.getProfile(user).getName())
                    .isEqualTo(request.getName());

    } finally {
            AdminSteps.deleteUser(userId);
        }
    }

    public static Stream<Arguments> nameInvalidData() {
        return Stream.of(
                Arguments.of(RandomData.getInvalidName(InvalidNameType.BLANK)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.ONE_WORD)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.LEADING_SPACE)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.TRAILING_SPACE)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.HAS_DIGITS)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.HAS_SPECIAL_SYMBOLS)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.HAS_MULTIPLE_SPACES)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.MORE_THAN_TWO_WORDS)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.HYPHENATED_NAME)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.APOSTROPHE)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.CYRILLIC)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.MIXED_ALPHABET)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.VERY_LONG_FIRST_NAME)),
                Arguments.of(RandomData.getInvalidName(InvalidNameType.VERY_LONG_LAST_NAME))
        );
    }

    @ParameterizedTest
    @MethodSource("nameInvalidData")
    public void userCanNotChangeProfileWithInvalidName(String name) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();

        try {
            UpdateProfileRequestModel request = RandomModelGenerator.generate(UpdateProfileRequestModel.class);
            request.setName(name);

            new CrudRequester(
                    RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                    Endpoint.UPDATE_PROFILE,
                    ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectName()
            ).put(request);

        } finally {
            AdminSteps.deleteUser(userId);
        }

    }
}
