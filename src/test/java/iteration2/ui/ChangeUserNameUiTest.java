package iteration2.ui;

import api.generators.InvalidNameType;
import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.models.request_models.UpdateProfileRequestModel;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;
import ui.pages.UserProfile;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;

public class ChangeUserNameUiTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanOpenEditProfilePageUiTest() {
        new UserDashboard().open().goToProfilePage().getEditProfileText().shouldBe(visible);
    }

    @Test
    @UserSession
    public void userCanChangeProfileName() {
        String newName = RandomData.getName();

        new UserProfile().open()
                .enterNewName(newName)
                .saveChanges()
                .chekAlertMessageAndAccept(BankAlert.NAME_UPDATED_SUCCESSFULLY.getMessage());

        String expectedNewName = SessionStorage.getSteps().getProfile().getName();
        softly.assertThat(newName).isEqualTo(expectedNewName);
    }

    @Test
    @UserSession
    public void userCanNotChangeProfileWithSameNameUiTest() {
        UpdateProfileRequestModel request = RandomModelGenerator.generate(UpdateProfileRequestModel.class);
        String newName = request.getName();
        SessionStorage.getSteps().updateProfile(request);

        new UserProfile().open()
                .enterNewName(newName)
                .saveChanges()
                .chekAlertMessageAndAccept(BankAlert.NEW_NAME_IS_THE_SAME.getMessage())
                .goToHomePage()
                .getWelcomeText()
                .shouldHave(text(newName));

        String actualName = SessionStorage.getSteps().getProfile().getName();
        softly.assertThat(actualName).isEqualTo(newName);
    }

    @Test
    @UserSession
    public void userCanNotChangeProfileWithInvalidNameUiTest() {
        String nameBefore = SessionStorage.getSteps().getProfile().getName();
        String newName = RandomData.getInvalidName(InvalidNameType.ONE_WORD);

        new UserProfile().open()
                .enterNewName(newName)
                .saveChanges()
                .chekAlertMessageAndAccept(BankAlert.NAME_MUST_CONTAINS_TWO_WORDS.getMessage());

        String nameAfter = SessionStorage.getSteps().getProfile().getName();
        softly.assertThat(nameBefore).isEqualTo(nameAfter);
    }
}
