package com.example.projectt.controller.web;

import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatting helpers for the templates: ${@fmt.money(price)}, ${@fmt.dateTime(order.createdAt)}. */
@Component("fmt")
public class ViewFormat {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);

    public String money(double value) {
        DecimalFormat df = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "$" + df.format(value);
    }

    public String percent(double value) {
        return (value == Math.floor(value) ? String.valueOf((long) value) : String.valueOf(value)) + "%";
    }

    public String dateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME);
    }

    public String label(Enum<?> value) {
        if (value == null) {
            return "";
        }
        String s = value.name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public String css(Enum<?> value) {
        return value == null ? "" : value.name().toLowerCase().replace('_', '-');
    }
}
