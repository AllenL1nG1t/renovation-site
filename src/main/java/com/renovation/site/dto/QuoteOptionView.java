package com.renovation.site.dto;

public class QuoteOptionView {
    private final String value;
    private final String label;

    public QuoteOptionView(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }
}
