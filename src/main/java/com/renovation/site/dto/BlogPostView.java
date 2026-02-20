package com.renovation.site.dto;

import java.time.LocalDateTime;

public class BlogPostView {
    private final Long id;
    private final String title;
    private final String summary;
    private final String content;
    private final String coverImagePath;
    private final LocalDateTime createdAt;

    public BlogPostView(Long id,
                        String title,
                        String summary,
                        String content,
                        String coverImagePath,
                        LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.content = content;
        this.coverImagePath = coverImagePath;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getContent() { return content; }
    public String getCoverImagePath() { return coverImagePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
