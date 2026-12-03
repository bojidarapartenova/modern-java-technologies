
package bg.sofia.uni.fmi.mjt.parking.vehicle;

import java.util.Objects;

public class LicensePlate {

    private static final int MIN_PLATE_LENGTH = 6;
    private static final int MAX_PLATE_LENGTH = 8;
    private static final int MIN_PREFIX_LENGTH = 1;
    private static final int MAX_PREFIX_LENGTH = 2;
    private static final int REQUIRED_DIGIT_COUNT = 4;
    private static final int MIN_SUFFIX_LENGTH = 1;
    private static final int MAX_SUFFIX_LENGTH = 2;

    private static final char SPACE = ' ';
    private static final char HYPHEN = '-';
    private static final char FIRST_DIGIT = '0';
    private static final char LAST_DIGIT = '9';

    private final String licensePlate;

    private LicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public static LicensePlate parse(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        String normalizedPlate = normalize(text);

        if (!hasValidLength(normalizedPlate)) {
            return null;
        }

        int prefixLength = getPrefixLength(normalizedPlate);

        if (prefixLength < MIN_PREFIX_LENGTH || prefixLength > MAX_PREFIX_LENGTH) {
            return null;
        }

        int digitEnd = prefixLength + REQUIRED_DIGIT_COUNT;

        if (digitEnd > normalizedPlate.length()
            || !containsFourDigits(normalizedPlate, prefixLength, digitEnd)) {
            return null;
        }

        int suffixLength = normalizedPlate.length() - digitEnd;

        if (suffixLength < MIN_SUFFIX_LENGTH || suffixLength > MAX_SUFFIX_LENGTH
            || !containsOnlyLetters(normalizedPlate, digitEnd)) {
            return null;
        }

        return new LicensePlate(normalizedPlate);
    }

    private static String normalize(String text) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char current = Character.toUpperCase(text.charAt(i));

            if (current == SPACE || current == HYPHEN) {
                continue;
            }

            result.append(normalizeCharacter(current));
        }

        return result.toString();
    }

    private static char normalizeCharacter(char character) {
        return switch (character) {
            case 'А' -> 'A';
            case 'В' -> 'B';
            case 'Е' -> 'E';
            case 'К' -> 'K';
            case 'М' -> 'M';
            case 'Н' -> 'H';
            case 'О' -> 'O';
            case 'Р' -> 'P';
            case 'С' -> 'C';
            case 'Т' -> 'T';
            case 'У' -> 'Y';
            case 'Х' -> 'X';
            default -> character;
        };
    }

    private static boolean hasValidLength(String plate) {
        return plate.length() >= MIN_PLATE_LENGTH
            && plate.length() <= MAX_PLATE_LENGTH;
    }

    private static int getPrefixLength(String plate) {
        int length = 0;

        while (length < plate.length() && isAllowedLetter(plate.charAt(length))) {
            length++;
        }

        return length;
    }

    private static boolean containsFourDigits(String plate, int start, int end) {
        for (int i = start; i < end; i++) {
            if (!isAllowedDigit(plate.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    private static boolean containsOnlyLetters(String plate, int start) {
        for (int i = start; i < plate.length(); i++) {
            if (!isAllowedLetter(plate.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    private static boolean isAllowedLetter(char character) {
        return switch (character) {
            case 'A', 'B', 'E', 'K', 'M', 'H',
                 'O', 'P', 'C', 'T', 'Y', 'X' -> true;
            default -> false;
        };
    }

    private static boolean isAllowedDigit(char character) {
        return character >= FIRST_DIGIT && character <= LAST_DIGIT;
    }

    @Override
    public String toString() {
        return licensePlate;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof LicensePlate other)) {
            return false;
        }

        return licensePlate.equals(other.licensePlate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(licensePlate);
    }
}
