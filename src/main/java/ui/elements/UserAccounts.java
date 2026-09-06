package ui.elements;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class UserAccounts extends BaseElement {
    private String accountNumber;
    private double balance;

    public UserAccounts(SelenideElement element) {
        super(element);

        String text = element.getText();

        Matcher accountMatcher = Pattern.compile("ACC\\d+").matcher(text);
        Matcher balanceMatcher = Pattern.compile("(\\d+\\.\\d+)").matcher(text);

        if (accountMatcher.find()) {
            accountNumber = accountMatcher.group();
        } else {
            accountNumber = "";
        }

        if (balanceMatcher.find()) {
            balance = Double.parseDouble(balanceMatcher.group());
        } else {
            balance = 0.0;
        }

        accountNumber = accountMatcher.group();
        balance = Double.parseDouble(balanceMatcher.group());
    }
}
