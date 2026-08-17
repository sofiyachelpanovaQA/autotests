package ui.pages;

import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

import static com.codeborne.selenide.Selenide.$;

@Getter
public class UserDashboard extends BasePage<UserDashboard> {
    private SelenideElement userInfo = $(Selectors.byClassName("user-info"));
    private SelenideElement welcomeText = $(Selectors.byClassName("welcome-text"));
    private SelenideElement name = welcomeText.find(Selectors.byTagName("span"));
    private SelenideElement createNewAccount = $(Selectors.byText("➕ Create New Account"));
    private SelenideElement depositMoney = $(Selectors.withText("Deposit Money"));
    private SelenideElement transferMoney = $(Selectors.withText("Make a Transfer"));

    @Override
    public String url() {
        return "/dashboard";
    }

    public UserDashboard createNewAccount() {
        createNewAccount.click();
        return this;
    }

    public DepositMoney goToDepositMoneyPage() {
        depositMoney.click();
        return new DepositMoney();
    }

    public TransferMoney goToTransferMoneyPage() {
        transferMoney.click();
        return new TransferMoney();
    }

    public UserProfile goToProfilePage() {
        userInfo.click();
        return new UserProfile();
    }
}
