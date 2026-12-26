package voteready.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Applies the age, citizenship and residence rules for voter registration. */
public class EligibilityService {
    public static final int VOTING_AGE = 18;
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

    /** The first 1 January, 1 April, 1 July or 1 October on or after the 18th birthday. */
    public LocalDate firstQualifyingDate(LocalDate birthDate) {
        LocalDate birthday = birthDate.plusYears(VOTING_AGE);
        LocalDate quarterStart = LocalDate.of(birthday.getYear(),
                (birthday.getMonthValue() - 1) / 3 * 3 + 1, 1);
        return birthday.equals(quarterStart) ? quarterStart : quarterStart.plusMonths(3);
    }

    public EligibilityResult check(LocalDate birthDate, boolean citizen, boolean resident,
                                   LocalDate today) {
        if (birthDate.isAfter(today)) {
            return new EligibilityResult(false, "The date of birth cannot be in the future.");
        }
        if (!citizen) {
            return new EligibilityResult(false, "Only citizens of India can register as voters.");
        }
        if (!resident) {
            return new EligibilityResult(false,
                    "Register in the constituency where you ordinarily live.");
        }
        LocalDate date = firstQualifyingDate(birthDate);
        if (date.isAfter(today)) {
            return new EligibilityResult(false,
                    "Not yet. Your first qualifying date is " + date.format(FORMAT) + ".");
        }
        return new EligibilityResult(true, "You meet the age rule since " + date.format(FORMAT)
                + ". Use Form 6 to register if you are not on the electoral roll.");
    }
}
