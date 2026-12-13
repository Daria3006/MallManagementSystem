package com.example.mallmanagementsystem.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

public final class QueryHelper {

    private QueryHelper() {
    }

    public static boolean containsIgnoreCase(String value, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        return value != null && value.toLowerCase(Locale.ROOT).contains(filter.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean equalsIgnoreCaseOrBlank(String value, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        return value != null && value.equalsIgnoreCase(filter.trim());
    }

    public static boolean inRange(double value, Double min, Double max) {
        if (min != null && value < min) return false;
        if (max != null && value > max) return false;
        return true;
    }

    public static boolean inRange(int value, Integer min, Integer max) {
        if (min != null && value < min) return false;
        if (max != null && value > max) return false;
        return true;
    }

    public static boolean inRange(String numericValue, Integer min, Integer max) {
        if (min == null && max == null) {
            return true;
        }
        if (numericValue == null || numericValue.isBlank()) {
            return false;
        }
        try {
            return inRange(Integer.parseInt(numericValue.trim()), min, max);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static int listSize(List<?> list) {
        return list != null ? list.size() : 0;
    }

    public static int compareIds(String a, String b) {
        if (a == null && b == null) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        boolean aNum = a.matches("\\d+");
        boolean bNum = b.matches("\\d+");
        if (aNum && bNum) {
            return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
        }
        return a.compareToIgnoreCase(b);
    }

    public static <T> List<T> filterAndSort(
            List<T> items,
            Predicate<T> filter,
            Map<String, Comparator<T>> comparators,
            String sortBy,
            String sortDir,
            String defaultSortBy
    ) {
        String resolvedKey = (sortBy != null && comparators.containsKey(sortBy)) ? sortBy : defaultSortBy;
        Comparator<T> comparator = comparators.get(resolvedKey);
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }
        return items.stream()
                .filter(filter)
                .sorted(comparator)
                .toList();
    }
}