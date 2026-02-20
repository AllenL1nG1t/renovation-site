package com.renovation.site.dto;

public class ServiceItemView {
    private final Long id;
    private final String title;
    private final String description;
    private final String imageUrl;

    public ServiceItemView(Long id, String title, String description, String imageUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
