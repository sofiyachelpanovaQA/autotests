package iteration1.ui;

import com.codeborne.selenide.Condition;
import api.generators.RandomModelGenerator;
import api.models.request_models.CreateUserRequestModel;
import org.junit.jupiter.api.Test;
import api.steps.AdminSteps;
import ui.pages.AdminPanel;
import ui.pages.LoginPage;
import ui.pages.UserDashboard;

public class LoginUserUiTest extends BaseUiTest {

    @Test
    public void adminCanLoginWithCorrectDataTest() {
        CreateUserRequestModel admin = CreateUserRequestModel.getAdmin();

        System.out.println("ADMIN USERNAME = [" + admin.getUsername() + "]");
        System.out.println("ADMIN PASSWORD = [" + admin.getPassword() + "]");

        new LoginPage().open().login(admin.getUsername(), admin.getPassword())
                .getPage(AdminPanel.class).getAdminPanelText().shouldBe(Condition.visible);
    }

    @Test
    public void userCanLoginWithCorrectData() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        AdminSteps.createUser(user);

        new LoginPage().open().login(user.getUsername(), user.getPassword())
                .getPage(UserDashboard.class).getWelcomeText()
                .shouldBe(Condition.visible).shouldHave(Condition.text("Welcome, noname!"));
    }
}
