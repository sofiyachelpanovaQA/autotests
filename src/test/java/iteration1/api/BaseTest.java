package iteration1.api;

import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.CreateUserResponseModel;
import api.steps.AdminSteps;
import common.extensions.*;
import common.storage.SessionStorage;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TimingExtension.class)
@ExtendWith(UserSessionExtension.class)
@ExtendWith(UserAccountExtension.class)
@ExtendWith(UserDepositExtension.class)
public class BaseTest {
    protected SoftAssertions softly;

    @BeforeEach
    public void setUpTest() {
        this.softly = new SoftAssertions();
    }

    @AfterEach
    public void afterTest() {
        softly.assertAll();
    }

    protected CreateUserResponseModel createUser(CreateUserRequestModel request) {
        return AdminSteps.createUser(request);
    }

    @AfterEach
    public void clear() {
        for (Long userId : SessionStorage.getIds()) {
            AdminSteps.deleteUser(userId);
        }
        SessionStorage.getIds().clear();
    }
}
