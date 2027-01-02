package net.winepicfin.extrabiomes.entity;

import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;

public final class WitchHatSeason {
    private static final MonthDay FIRST_DAY = MonthDay.of(Month.OCTOBER, 24);
    private static final MonthDay LAST_DAY = MonthDay.of(Month.NOVEMBER, 2);
    private static final String ALL_YEAR_NAME = "maclean593";

    private WitchHatSeason() {
    }

    public static boolean wearsWitchHat(String mobName, LocalDate date) {
        MonthDay day = MonthDay.from(date);
        boolean inSeason = !day.isBefore(FIRST_DAY) && !day.isAfter(LAST_DAY);
        return inSeason || ALL_YEAR_NAME.equals(mobName);
    }
}
