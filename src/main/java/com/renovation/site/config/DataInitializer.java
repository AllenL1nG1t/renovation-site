package com.renovation.site.config;

import com.renovation.site.model.AdminUser;
import com.renovation.site.model.BlogPost;
import com.renovation.site.model.QuoteOption;
import com.renovation.site.model.QuoteOptionType;
import com.renovation.site.model.ServiceArea;
import com.renovation.site.model.ServiceItem;
import com.renovation.site.repository.AdminUserRepository;
import com.renovation.site.repository.BlogPostRepository;
import com.renovation.site.repository.QuoteOptionRepository;
import com.renovation.site.repository.ServiceAreaRepository;
import com.renovation.site.repository.ServiceItemRepository;
import com.renovation.site.service.AdminAuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(AdminUserRepository adminRepository,
                           ServiceAreaRepository areaRepository,
                           QuoteOptionRepository quoteOptionRepository,
                           ServiceItemRepository serviceItemRepository,
                           BlogPostRepository blogPostRepository,
                           AdminAuthService authService) {
        return args -> {
            if (adminRepository.count() == 0) {
                AdminUser admin = new AdminUser();
                admin.setUsername("admin");
                admin.setPasswordHash(authService.encode("Admin@123"));
                adminRepository.save(admin);
            }

            if (areaRepository.count() == 0) {
                ServiceArea a = new ServiceArea();
                a.setCity("北京");
                a.setZipCode("100000");
                areaRepository.save(a);

                ServiceArea b = new ServiceArea();
                b.setCity("上海");
                b.setZipCode("200000");
                areaRepository.save(b);

                ServiceArea c = new ServiceArea();
                c.setCity("深圳");
                c.setZipCode("518000");
                areaRepository.save(c);
            }

            if (quoteOptionRepository.countByOptionType(QuoteOptionType.STYLE) == 0) {
                quoteOptionRepository.save(option(QuoteOptionType.STYLE, "modern", "Modern", "现代", 10, BigDecimal.valueOf(1080)));
                quoteOptionRepository.save(option(QuoteOptionType.STYLE, "luxury", "Luxury", "轻奢", 20, BigDecimal.valueOf(1280)));
                quoteOptionRepository.save(option(QuoteOptionType.STYLE, "scandinavian", "Scandinavian", "北欧", 30, BigDecimal.valueOf(980)));
                quoteOptionRepository.save(option(QuoteOptionType.STYLE, "chinese", "Chinese", "中式", 40, BigDecimal.valueOf(1180)));
            }

            if (quoteOptionRepository.countByOptionType(QuoteOptionType.BUDGET) == 0) {
                quoteOptionRepository.save(option(QuoteOptionType.BUDGET, "100k-200k", "100k - 200k", "10万 - 20万", 10, null));
                quoteOptionRepository.save(option(QuoteOptionType.BUDGET, "200k-350k", "200k - 350k", "20万 - 35万", 20, null));
                quoteOptionRepository.save(option(QuoteOptionType.BUDGET, "350k-500k", "350k - 500k", "35万 - 50万", 30, null));
                quoteOptionRepository.save(option(QuoteOptionType.BUDGET, "500k-plus", "500k+", "50万以上", 40, null));
            }

            if (serviceItemRepository.countByActiveTrue() == 0) {
                serviceItemRepository.save(serviceItem(
                        "Living Room Upgrade",
                        "客厅升级",
                        "Lighting, feature wall and storage optimization with better flow.",
                        "灯光、背景墙与收纳动线一体化升级。",
                        "https://images.unsplash.com/photo-1493666438817-866a91353ca9?auto=format&fit=crop&w=900&q=80",
                        10
                ));
                serviceItemRepository.save(serviceItem(
                        "Kitchen Remodel",
                        "厨房焕新",
                        "Efficient work triangle and durable anti-moisture materials.",
                        "高效厨房动线与耐用防潮材料。",
                        "https://images.unsplash.com/photo-1556912172-45b7abe8b7e1?auto=format&fit=crop&w=900&q=80",
                        20
                ));
                serviceItemRepository.save(serviceItem(
                        "Whole-Home Renovation",
                        "全屋整装",
                        "From concept to handover with standard project governance.",
                        "从方案到交付，标准化全流程管理。",
                        "https://images.unsplash.com/photo-1616137466211-f939a420be84?auto=format&fit=crop&w=900&q=80",
                        30
                ));
                serviceItemRepository.save(serviceItem(
                        "Partial Renovation",
                        "局部改造",
                        "Bathroom, waterproofing, floor heating and wall updates.",
                        "卫生间、防水、地暖与墙面系统升级。",
                        "https://images.unsplash.com/photo-1507652955-f3dcef5a3be5?auto=format&fit=crop&w=900&q=80",
                        40
                ));
            }

            if (blogPostRepository.count() == 0) {
                BlogPost post = new BlogPost();
                post.setSlug("renovation-budget-guide");
                post.setTitleEn("How to Plan a Renovation Budget in 2026");
                post.setTitleZh("2026 装修预算规划指南");
                post.setSummaryEn("A practical framework for planning style, materials, and timeline without budget drift.");
                post.setSummaryZh("一套可执行的方法，帮你在风格、材料和工期之间平衡预算。");
                post.setContentEn("Start with must-have functions, then allocate 15% contingency. Lock core materials early and track milestone payments.");
                post.setContentZh("先明确刚需功能，再预留15%机动预算。优先锁定主材，并按节点跟踪付款。");
                post.setCoverImagePath("https://images.unsplash.com/photo-1505691938895-1758d7feb511?auto=format&fit=crop&w=1200&q=80");
                post.setSortOrder(10);
                post.setPublished(true);
                blogPostRepository.save(post);
            }
        };
    }

    private QuoteOption option(QuoteOptionType type,
                               String valueCode,
                               String labelEn,
                               String labelZh,
                               int sortOrder,
                               BigDecimal unitPrice) {
        QuoteOption option = new QuoteOption();
        option.setOptionType(type);
        option.setValueCode(valueCode);
        option.setLabelEn(labelEn);
        option.setLabelZh(labelZh);
        option.setSortOrder(sortOrder);
        option.setUnitPrice(unitPrice);
        option.setActive(true);
        return option;
    }

    private ServiceItem serviceItem(String titleEn,
                                    String titleZh,
                                    String descriptionEn,
                                    String descriptionZh,
                                    String imageUrl,
                                    int sortOrder) {
        ServiceItem item = new ServiceItem();
        item.setTitleEn(titleEn);
        item.setTitleZh(titleZh);
        item.setDescriptionEn(descriptionEn);
        item.setDescriptionZh(descriptionZh);
        item.setImageUrl(imageUrl);
        item.setSortOrder(sortOrder);
        item.setActive(true);
        return item;
    }
}
