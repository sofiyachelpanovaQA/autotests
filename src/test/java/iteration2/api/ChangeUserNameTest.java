package iteration2.api;

import api.dao.UserDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.InvalidNameType;
import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.response_models.UpdateProfileResponseModel;
import api.steps.DataBaseSteps;
import iteration1.api.BaseTest;
import api.models.request_models.CreateUserRequestModel;
import api.models.request_models.UpdateProfileRequestModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import api.skelethon.Endpoint;
import api.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.steps.UserSteps;

import java.util.stream.Stream;

public class ChangeUserNameTest extends BaseTest {

    @Test
    public void userCanChangeProfile() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);
        UpdateProfileRequestModel request = RandomModelGenerator.generate(UpdateProfileRequestModel.class);

        UpdateProfileResponseModel updateProfileResponse = new UserSteps(user).updateProfile(request);

        softly.assertThat(new UserSteps(user).getProfile().getName())
                .isEqualTo(request.getName());

        UserDao userDao = DataBaseSteps.getUserByUsername(user.getUsername());
        DaoAndModelAssertions.assertThat(updateProfileResponse.getCustomer(), userDao);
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
                Arguments.of(RandomData.getInvalidName(InvalidNameType.MIXED_ALPHABET))
        );
    }

    @ParameterizedTest
    @MethodSource("nameInvalidData")
    public void userCanNotChangeProfileWithInvalidName(String name) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);

        UpdateProfileRequestModel request = RandomModelGenerator.generate(UpdateProfileRequestModel.class);
        request.setName(name);

        new CrudRequester(
                RequestSpecs.authAsUser(user),
                Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectName()
        ).put(request);

        softly.assertThat(new UserSteps(user).getProfile().getName()).isNull();

        UserDao userDao = DataBaseSteps.getUserByUsername(user.getUsername());
        softly.assertThat(userDao.getName()).isNull();
    }
}
