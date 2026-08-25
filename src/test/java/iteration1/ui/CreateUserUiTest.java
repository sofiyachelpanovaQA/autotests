package iteration1.ui;

import api.generators.InvalidUsernameType;
import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.UsersResponseModel;
import common.annotations.AdminSession;
import org.junit.jupiter.api.Test;
import api.steps.AdminSteps;
import ui.pages.AdminPanel;
import ui.pages.BankAlert;


import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class CreateUserUiTest extends BaseUiTest {

    @Test
    @AdminSession
    public void adminCanCreateUserWithCorrectData() {

        // STEP 1: Admin has created user
        CreateUserRequestModel newUser = RandomModelGenerator.generate(CreateUserRequestModel.class);
        assertTrue(new AdminPanel().open().createUser(newUser)
                // STEP 2: Alert is "✅ User created successfully!"
                .chekAlertMessageAndAccept(BankAlert.USER_CREATED_SUCCESSFULLY.getMessage())
                .shouldContainUser(newUser.getUsername())
                .getAllUsers()
                .stream()
                .anyMatch(userBage -> userBage.getUsername().equals(newUser.getUsername())));

        // STEP 3: Created User is in API request to all users
        UsersResponseModel createdUser = Arrays.stream(AdminSteps.getUsers())
                .filter(u -> u.getUsername().equals(newUser.getUsername()))
                .findFirst()
                .get();

        softly.assertThat(createdUser)
                .usingRecursiveComparison()
                .ignoringFields("id", "accounts", "name", "password")
                .isEqualTo(newUser);

        AdminSteps.deleteUser(createdUser.getId());
    }

    @Test
    @AdminSession
    public void adminCanNotCreateUserWithIncorrectData() {

        // STEP 2: Admin has created user
        CreateUserRequestModel newUser = RandomModelGenerator.generate(CreateUserRequestModel.class);
        newUser.setUsername(RandomData.getInvalidUsername(InvalidUsernameType.TOO_SHORT));
        assertTrue(new AdminPanel().open().createUser(newUser)
                // STEP 3: Alert is "Username must be between 3 and 15 characters"
                .chekAlertMessageAndAccept(BankAlert.USERNAME_MUST_BE_BETWEEN_3_AND_15_CHARACTERS.getMessage())
                .getAllUsers()
                .stream()
                .noneMatch(userBage -> userBage.getUsername().equals(newUser.getUsername())));

        // STEP 4: Created User is NOT in API request to all users
        long usersCount = Arrays.stream(AdminSteps.getUsers())
                .filter(u -> u.getUsername().equals(newUser.getUsername()))
                .count();

        assertThat(usersCount).isZero();
    }

}
