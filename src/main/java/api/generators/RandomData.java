package api.generators;

import org.apache.commons.lang3.RandomUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;


import static org.apache.commons.lang3.RandomStringUtils.randomAlphabetic;
import static org.apache.commons.lang3.RandomStringUtils.randomNumeric;

public class RandomData {
    private RandomData() {}
    private static final char[] INVALID_USERNAME_SYMBOLS = {
            '!', '@', '#', '$', '%', '^', '&', '*',
            '(', ')', '+', '=', '{', '}', '[',
            ']', ':', ';', '"', '\'', '<', '>',
            ',', '?', '/', '\\', '|', '~', '`'
    };
    private static char randomSymbol = INVALID_USERNAME_SYMBOLS[
            RandomUtils.nextInt(0, INVALID_USERNAME_SYMBOLS.length)];

    private static final String CYRILLIC = "абвгдеёжзийклмнопрстуфхцчшщьыъэюя";

    private static String randomCyrillicWord() {
        int length = RandomUtils.nextInt(3, 11);

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            sb.append(CYRILLIC.charAt(RandomUtils.nextInt(0, CYRILLIC.length())));
        }

        return sb.toString();
    }

    private static String randomWord() {
        return randomAlphabetic(3, 15);
    }

    public static int getRepeatCount() {
        Random random = new Random();
        return random.nextInt(6);
    }

    public static String getUsername() {
        return randomWord();
    }

    public static String getPassword() {
        return randomAlphabetic(3).toUpperCase() +
                randomAlphabetic(5).toLowerCase() +
                randomNumeric(3) + "$";
    }

    public static double getBalance() {
        double value = Math.random() * 5000 + 1;
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(2, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public static double getAmount() {
        return Math.round((Math.random() * 10000 + 1) * 10 / 10);
    }




    public static String getInvalidUsername(InvalidUsernameType type) {
        switch (type) {
            case BLANK:
                return "   ";

            case TOO_SHORT:
                return randomAlphabetic(2);

            case TOO_LONG:
                return randomAlphabetic(16);

            case INVALID_SYMBOL:
                String username = randomAlphabetic(5);
                int position = RandomUtils.nextInt(0, username.length());

                return username.substring(0, position)
                        + randomSymbol
                        + username.substring(position);

            case WITH_SPACES:
                return randomAlphabetic(3) + " " + randomAlphabetic(3);

            default:
                throw new IllegalArgumentException();
        }
    }

    public static String getInvalidPassword(InvalidPasswordType type) {
        switch (type) {
            case BLANK:
                return "   ";

            case TOO_SHORT:
                return randomAlphabetic(1).toUpperCase() +
                        randomAlphabetic(1).toLowerCase() +
                        randomNumeric(1) + randomSymbol;

            case NO_SPECIAL:
                return randomAlphabetic(3).toUpperCase() +
                        randomAlphabetic(5).toLowerCase() +
                        randomNumeric(3);
            case NO_UPPERCASE:
                return randomAlphabetic(8).toLowerCase() +
                        randomNumeric(3) + randomSymbol;

            case NO_LOWERCASE:
                return randomAlphabetic(8).toUpperCase() +
                        randomNumeric(3) + randomSymbol;

            case WITH_SPACES:
                return randomAlphabetic(3).toUpperCase() +
                        randomAlphabetic(5).toLowerCase() + " " +
                        randomNumeric(3) + randomSymbol;

            case NO_DIGIT:
                return randomAlphabetic(3).toUpperCase() +
                        randomAlphabetic(5).toLowerCase() + randomSymbol;

            default:
                throw new IllegalArgumentException();
        }
    }

    public static long getRandomIdWithException(long exclude) {
        Random random = new Random();
        long raw = random.nextInt(999);
        return (raw == exclude) ? raw + 1 : raw;
    }

    public static String getName() {
        return randomWord() + " " + randomWord();
    }

    public static String getInvalidName(InvalidNameType type) {
        switch (type) {

            case EMPTY:
                return "";

            case BLANK:
                return "     ";

            case ONE_WORD:
                return randomWord();

            case TOO_SHORT_FIRST_NAME:
                return randomAlphabetic(1) + " " + randomWord();

            case TOO_SHORT_LAST_NAME:
                return randomWord() + " " + randomAlphabetic(1);

            case HAS_DIGITS:
                return randomWord() + randomNumeric(1) + " " + randomWord();

            case HAS_SPECIAL_SYMBOLS:
                return randomWord() + randomSymbol + " " + randomWord();

            case HAS_MULTIPLE_SPACES:
                return randomWord() + "   " + randomWord();

            case LEADING_SPACE:
                return " " + randomWord() + " " + randomWord();

            case TRAILING_SPACE:
                return randomWord() + " " + randomWord() + " ";

            case MORE_THAN_TWO_WORDS:
                return randomWord() + " " + randomWord() + " " + randomWord();

            case HYPHENATED_NAME:
                return randomWord() + "-" + randomWord() + " " + randomWord();

            case APOSTROPHE:
                return randomWord() + "'" + randomWord() + " " + randomWord();

            case CYRILLIC:
                return randomCyrillicWord() + " " + randomCyrillicWord();

            case MIXED_ALPHABET:
                return randomWord() + " " + randomCyrillicWord();

            case VERY_LONG_FIRST_NAME:
                return randomAlphabetic(100) + " " + randomWord();

            case VERY_LONG_LAST_NAME:
                return randomWord() + " " + randomAlphabetic(100);

            default:
                throw new IllegalArgumentException();
        }

    }

    public static double getInvalidBalance(InvalidAmountType type) {
        switch (type) {
            case LESS_THEN_MIN:
                double min = -1000.0;
                double max = 0.01;
                return min + (max - min) * Math.random();

            case MORE_THEN_MAX:
                double min2 = 5000.01;
                double max2 = 20000.00;
                return min2 + (max2 - min2) * Math.random();
            default:
                throw new IllegalArgumentException();
        }
    }

    public static String getNonExistAccountNumber(long lastCreatedAccountId) {
        Random random = new Random();
        int randomStep = 1 + random.nextInt(9);
        long newId = lastCreatedAccountId + randomStep;
        return "ACC" + newId;
    }

}
