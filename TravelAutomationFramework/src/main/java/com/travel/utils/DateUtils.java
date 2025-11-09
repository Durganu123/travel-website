package com.travel.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtils {

    public static String getNextMonthDate() {
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        return nextMonth.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public static String getNextMonthDateFormatted(String pattern) {
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        return nextMonth.format(DateTimeFormatter.ofPattern(pattern));
    }

    public static int getNextMonthDay() {
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        return nextMonth.getDayOfMonth();
    }

    public static String getNextMonthName() {
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        return nextMonth.getMonth().toString();
    }

    public static int getNextMonthYear() {
        LocalDate nextMonth = LocalDate.now().plusMonths(1);
        return nextMonth.getYear();
    }
}
