package ui.pages;

import com.codeborne.selenide.*;
import lombok.Getter;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selectors.byXpath;
import static com.codeborne.selenide.Selenide.$;

@Getter
public class TransferMoney extends BasePage<TransferMoney> {
    private SelenideElement makeATransferText = $(Selectors.withText("Make a Transfer"));
    private SelenideElement chooseAccountField = $(Selectors.byText("-- Choose an account --"));
    private ElementsCollection accountsDropdown = chooseAccountField.parent().findAll("option").filter(not((Condition.attribute("value", ""))));
    private SelenideElement enterRecipientNameField = $(Selectors.byAttribute("placeholder", "Enter recipient name"));
    private SelenideElement enterRecipientAccountNumberField = $(Selectors.byAttribute("placeholder", "Enter recipient account number"));
    private SelenideElement enterAmountField = $(Selectors.byAttribute("placeholder", "Enter amount"));
    private SelenideElement transferButton = $(byXpath("//button[contains(., 'Send Transfer')]"));
    private SelenideElement confirmCheck = $(Selectors.byAttribute("id", "confirmCheck"));

    @Override
    public String url() {
        return "/transfer";
    }

    public TransferMoney openAccountsDropdown(int elementsCount) {
        chooseAccountField.click();
        accountsDropdown.shouldHave(CollectionCondition.size(elementsCount));
        return this;
    }

    public TransferMoney chooseAccount(long id) {
        chooseAccountField.click();
        $(Selectors.by("value", Long.toString(id))).click();
        return this;
    }

    public TransferMoney enterAmount (double amount) {
        enterAmountField.setValue(Double.toString(amount));
        return this;
    }

    public TransferMoney enterRecipientName(String name) {
        enterRecipientNameField.setValue(name);
        return this;
    }

    public TransferMoney enterRecipientAccountNumber(String accountNumber) {
        enterRecipientAccountNumberField.setValue(accountNumber);
        return this;
    }

    public TransferMoney transfer() {
        transferButton.click();
        return this;
    }

    public TransferMoney checkBox(boolean flag) {
        confirmCheck.setSelected(flag);
        return this;
    }

    public TransferMoney fillForm(
            long accountId,
            String recipientName,
            String recipientAccountNumber,
            double amount,
            boolean checkbox,
            TransferField skipField) {

        if (skipField != TransferField.ACCOUNT) {
            chooseAccount(accountId);
        }

        if (skipField != TransferField.RECIPIENT_NAME) {
            enterRecipientName(recipientName);
        }

        if (skipField != TransferField.RECIPIENT_ACCOUNT_NUMBER) {
            enterRecipientAccountNumber(recipientAccountNumber);
        }

        if (skipField != TransferField.AMOUNT) {
            enterAmount(amount);
        }

        if (skipField != TransferField.CHECKBOX) {
            checkBox(checkbox);
        }

        return this;
    }

    public TransferMoney fillForm(
            long accountId,
            String recipientName,
            String recipientAccountNumber,
            double amount,
            boolean checkbox) {
                chooseAccount(accountId);
                enterRecipientName(recipientName);
                enterRecipientAccountNumber(recipientAccountNumber);
                enterAmount(amount);
                checkBox(checkbox);
                return this;
    }
}
