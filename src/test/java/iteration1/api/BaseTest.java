package iteration1.api;

import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.CreateUserResponseModel;
import api.steps.AdminSteps;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;

public class BaseTest {
    protected SoftAssertions softly;
    protected final List<Long> userIds = new ArrayList<>();

    @BeforeEach
    public void setUpTest() {
        this.softly = new SoftAssertions();
    }

    @AfterEach
    public void afterTest() {
        softly.assertAll();
    }

    protected CreateUserResponseModel createUser(CreateUserRequestModel request) {
        CreateUserResponseModel user = AdminSteps.createUser(request);
        userIds.add(user.getId());
        return user;
    }

    @AfterEach
    public void clear() {
        for (Long userId : userIds) {
            AdminSteps.deleteUser(userId);
        }
        userIds.clear();
    }
}
