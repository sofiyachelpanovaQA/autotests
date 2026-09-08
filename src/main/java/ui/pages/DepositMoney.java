package ui.pages;

import com.codeborne.selenide.*;
import common.utils.RetryUtils;
import lombok.Getter;
import ui.elements.UserAccounts;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selectors.byXpath;
import static com.codeborne.selenide.Selenide.$;

@Getter
public class DepositMoney extends BasePage<DepositMoney> {
    private SelenideElement depositMoneyText = $(Selectors.withText("Deposit Money"));
    private SelenideElement chooseAccountField = $(Selectors.byText("-- Choose an account --"));
    private SelenideElement enterAmountField = $(Selectors.byAttribute("placeholder", "Enter amount"));
    private SelenideElement depostButton = $(byXpath("//button[contains(., 'Deposit')]"));
    private ElementsCollection accountsDropdown = $(Selectors.byText("-- Choose an account --")).parent().findAll("option").filter(not((Condition.attribute("value", ""))));

    @Override
    public String url() {
        return "/deposit";
    }

    public DepositMoney openAccountsDropdown(int elementsCount) {
        chooseAccountField.click();
        return this;
    }

    public DepositMoney chooseAccount(long id) {
        chooseAccountField.click();
        $(Selectors.by("value", Long.toString(id))).click();
        return this;
    }

    public DepositMoney enterBalance(double balance) {
        enterAmountField.setValue(Double.toString(balance));
        return this;
    }

    public List<UserAccounts> getAccounts() {
        accountsDropdown.shouldHave(CollectionCondition.sizeGreaterThan(0));
        return RetryUtils.retry(
                () -> generatePageElements(accountsDropdown, UserAccounts::new),
                list -> list != null && !list.isEmpty(),
                3,
                1000
        );
    }

    public DepositMoney deposit() {
        depostButton.click();
        return this;
    }
}
