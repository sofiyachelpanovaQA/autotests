package ui.pages;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import common.utils.RetryUtils;

import static com.codeborne.selenide.Selenide.$;

public class LoginPage extends BasePage<LoginPage> {
    private SelenideElement button = $("button");

    @Override
    public String url() {
        return "/login";
    }

    public LoginPage login(String username, String password) {
        String usernameFieldValueBefore = usernameInput.getValue();
        System.out.println("ИМЯ ДО " + usernameFieldValueBefore);
        System.out.println("URL: " + WebDriverRunner.url());
        System.out.println("USERNAME DISPLAYED: " + usernameInput.isDisplayed());
        System.out.println("USERNAME ENABLED: " + usernameInput.isEnabled());
        System.out.println("USERNAME VALUE: " + usernameInput.getValue());
        System.out.println("USERNAME HTML: " + usernameInput.getAttribute("outerHTML"));
//        RetryUtils.retry(
        usernameInput.click();
        usernameInput.setValue(username);
//                value -> value.equals(username),
//                3,
//                1000);
        System.out.println("NAME AFTER " + usernameInput.getValue());
        System.out.println("USERNAME HTML AFTER: "
                + usernameInput.getAttribute("outerHTML"));


        String passwordFieldValueBefore = passwordInput.getValue();
        System.out.println("Password ДО " + passwordFieldValueBefore);
        System.out.println("Password HTML: " + passwordInput.getAttribute("outerHTML"));
//        RetryUtils.retry(
        passwordInput.click();
        passwordInput.setValue(password);
//                value -> value.equals(password),
//                3,
//                1000);
        System.out.println("Password AFTER " + passwordInput.getValue());
        System.out.println("Password HTML AFTER: "
                + passwordInput.getAttribute("outerHTML"));
        button.click();
        return this;
    }
}
