package ui.pages;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import common.utils.RetryUtils;
import lombok.Getter;

import static com.codeborne.selenide.Selectors.byXpath;
import static com.codeborne.selenide.Selenide.$;

@Getter
public class UserProfile extends BasePage<UserProfile> {
    private SelenideElement editProfileText = $(Selectors.withText("Edit Profile"));
    private SelenideElement enterNewNameField = $(Selectors.byAttribute("placeholder", "Enter new name"));
    private SelenideElement saveChangesButton = $(byXpath("//button[contains(., 'Save Changes')]"));
    private SelenideElement homeButton = $(byXpath("//button[contains(., 'Home')]"));
    @Override
    public String url() {
        return "/edit-profile";
    }

    public UserProfile enterNewNameWithRetry(String name) {
        String valueBefore = enterNewNameField.getText();
        RetryUtils.retry(
                () -> enterNewNameField.setValue(name).getText(),
                value -> value.equals(valueBefore),
                3,
                1000);
        return this;
    }

    public UserProfile enterNewName(String name) {
        enterNewNameField.click();
        enterNewNameField.clear();
        enterNewNameField.sendKeys(name);
        return this;
    }

    public UserProfile saveChanges() {
        saveChangesButton.click();
        return this;
    }

    public UserDashboard goToHomePage() {
        homeButton.click();
        return new UserDashboard();
    }
}
