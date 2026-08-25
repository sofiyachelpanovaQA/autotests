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
        String valueBefore = enterNewNameField.getValue();
        System.out.println("Поле ДО: " + valueBefore);
        RetryUtils.retry(
                () -> {
                    String str = enterNewNameField.setValue(name).getValue();
                    System.out.println("Введенное значение" + str);
                    return str;
                },
                value -> {
                    boolean isEqual = !value.equals(valueBefore);
                    System.out.println("Значение введенное равно значению ДО: " + isEqual);
                    return isEqual;
                },
                10,
                500);
        return this;
    }

    public UserProfile enterSameNameWithRetry(String name) {
        String valueBefore = enterNewNameField.getValue();
        System.out.println("Поле ДО: " + valueBefore);
        RetryUtils.retry(
                () -> {
                    String str = enterNewNameField.setValue(name).getValue();
                    System.out.println("Введенное значение" + str);
                    return str;
                },
                value -> {
                    boolean isEqual = value.equals(valueBefore);
                    System.out.println("Значение введенное равно значению ДО: " + isEqual);
                    return isEqual;
                },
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
