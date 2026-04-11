package com.example.vacancyscraper.filter;

public abstract class BaseFilter {
    protected boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }

    protected String likePattern(String value) {
        return "%" + value.toLowerCase() + "%";
    }
}
