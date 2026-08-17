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

        Pattern pattern = Pattern.compile(
                "^(\\S+) \\(Balance: \\$(\\d+(?:\\.\\d+)?)\\)$"
        );
        Matcher matcher = pattern.matcher(text);

        accountNumber = matcher.group(1);
        balance = Double.parseDouble(matcher.group(2));
    }
}
