package com.renovation.site.service;

import com.renovation.site.dto.BlogPostView;
import com.renovation.site.model.BlogPost;
import com.renovation.site.repository.BlogPostRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class BlogService {

    private final BlogPostRepository blogPostRepository;

    public BlogService(BlogPostRepository blogPostRepository) {
        this.blogPostRepository = blogPostRepository;
    }

    public List<BlogPostView> listPublished(Locale locale) {
        boolean zh = isZh(locale);
        return blogPostRepository.findByPublishedTrueOrderBySortOrderAscCreatedAtDesc().stream()
                .map(post -> toView(post, zh))
                .toList();
    }

    public BlogPostView findPublished(Long id, Locale locale) {
        boolean zh = isZh(locale);
        return blogPostRepository.findByIdAndPublishedTrue(id).map(post -> toView(post, zh)).orElse(null);
    }

    public List<BlogPost> listAllForAdmin() {
        return blogPostRepository.findAllByOrderBySortOrderAscCreatedAtDesc();
    }

    public BlogPost add(String titleEn,
                        String titleZh,
                        String summaryEn,
                        String summaryZh,
                        String contentEn,
                        String contentZh,
                        String coverImagePath,
                        Integer sortOrder,
                        boolean published) {
        BlogPost post = new BlogPost();
        post.setSlug(buildSlug(titleEn));
        post.setTitleEn(titleEn.trim());
        post.setTitleZh(titleZh.trim());
        post.setSummaryEn(summaryEn.trim());
        post.setSummaryZh(summaryZh.trim());
        post.setContentEn(contentEn.trim());
        post.setContentZh(contentZh.trim());
        post.setCoverImagePath(coverImagePath == null ? "" : coverImagePath.trim());
        post.setSortOrder(sortOrder == null ? 0 : sortOrder);
        post.setPublished(published);
        return blogPostRepository.save(post);
    }

    public BlogPost update(Long id,
                           String titleEn,
                           String titleZh,
                           String summaryEn,
                           String summaryZh,
                           String contentEn,
                           String contentZh,
                           String coverImagePath,
                           Integer sortOrder,
                           boolean published) {
        BlogPost post = blogPostRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Blog post not found: " + id));
        post.setSlug(buildSlug(titleEn));
        post.setTitleEn(titleEn.trim());
        post.setTitleZh(titleZh.trim());
        post.setSummaryEn(summaryEn.trim());
        post.setSummaryZh(summaryZh.trim());
        post.setContentEn(contentEn.trim());
        post.setContentZh(contentZh.trim());
        post.setCoverImagePath(coverImagePath == null ? "" : coverImagePath.trim());
        post.setSortOrder(sortOrder == null ? 0 : sortOrder);
        post.setPublished(published);
        return blogPostRepository.save(post);
    }

    public void delete(Long id) {
        blogPostRepository.deleteById(id);
    }

    private BlogPostView toView(BlogPost post, boolean zh) {
        return new BlogPostView(
                post.getId(),
                zh ? post.getTitleZh() : post.getTitleEn(),
                zh ? post.getSummaryZh() : post.getSummaryEn(),
                zh ? post.getContentZh() : post.getContentEn(),
                post.getCoverImagePath(),
                post.getCreatedAt()
        );
    }

    private boolean isZh(Locale locale) {
        return locale != null && locale.getLanguage().toLowerCase().startsWith("zh");
    }

    private String buildSlug(String title) {
        if (title == null || title.isBlank()) {
            return "post";
        }
        String normalized = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-");
        return normalized.isBlank() ? "post" : normalized;
    }
}
