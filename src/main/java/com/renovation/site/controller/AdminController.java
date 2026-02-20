package com.renovation.site.controller;

import com.renovation.site.model.BlogPost;
import com.renovation.site.model.QuoteOption;
import com.renovation.site.model.QuoteOptionType;
import com.renovation.site.model.QuoteRequest;
import com.renovation.site.model.ServiceArea;
import com.renovation.site.model.ServiceItem;
import com.renovation.site.service.AdminAuthService;
import com.renovation.site.service.BlogService;
import com.renovation.site.service.FileStorageService;
import com.renovation.site.service.QuoteOptionService;
import com.renovation.site.service.QuoteService;
import com.renovation.site.service.ServiceAreaService;
import com.renovation.site.service.ServiceItemService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminAuthService adminAuthService;
    private final ServiceAreaService areaService;
    private final QuoteService quoteService;
    private final QuoteOptionService quoteOptionService;
    private final ServiceItemService serviceItemService;
    private final BlogService blogService;
    private final FileStorageService fileStorageService;

    public AdminController(AdminAuthService adminAuthService,
                           ServiceAreaService areaService,
                           QuoteService quoteService,
                           QuoteOptionService quoteOptionService,
                           ServiceItemService serviceItemService,
                           BlogService blogService,
                           FileStorageService fileStorageService) {
        this.adminAuthService = adminAuthService;
        this.areaService = areaService;
        this.quoteService = quoteService;
        this.quoteOptionService = quoteOptionService;
        this.serviceItemService = serviceItemService;
        this.blogService = blogService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "admin-login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        HttpSession session,
                        Model model) {
        if (!adminAuthService.authenticate(username, password)) {
            model.addAttribute("error", "Invalid username or password");
            return "admin-login";
        }
        session.setAttribute("admin", username);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session,
                            Model model,
                            Locale locale,
                            @RequestParam(value = "tab", required = false, defaultValue = "areas") String tab) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }

        List<ServiceArea> areas = areaService.listAll();
        List<QuoteRequest> quotes = quoteService.listAll();
        List<QuoteOption> styleOptions = quoteOptionService.listAllForAdmin(QuoteOptionType.STYLE);
        List<QuoteOption> budgetOptions = quoteOptionService.listAllForAdmin(QuoteOptionType.BUDGET);
        List<ServiceItem> serviceItems = serviceItemService.listAllForAdmin();
        List<BlogPost> blogs = blogService.listAllForAdmin();

        model.addAttribute("areas", areas);
        model.addAttribute("quotes", quotes);
        model.addAttribute("quoteCount", quotes.size());
        model.addAttribute("areaCount", areas.size());
        model.addAttribute("styleOptions", styleOptions);
        model.addAttribute("budgetOptions", budgetOptions);
        model.addAttribute("serviceItems", serviceItems);
        model.addAttribute("blogs", blogs);
        model.addAttribute("selectedLang", locale == null ? "en" : locale.toLanguageTag());
        model.addAttribute("activeTab", tab == null || tab.isBlank() ? "areas" : tab);
        return "admin-dashboard";
    }

    @PostMapping("/areas")
    public String addArea(@RequestParam("city") String city,
                          @RequestParam("zipCode") String zipCode,
                          @RequestParam(value = "lang", required = false) String lang,
                          @RequestParam(value = "tab", required = false) String tab,
                          HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        areaService.add(city, zipCode);
        return dashboardRedirect(lang, defaultTab(tab, "areas"));
    }

    @PostMapping("/areas/update")
    public String updateArea(@RequestParam("id") Long id,
                             @RequestParam("city") String city,
                             @RequestParam("zipCode") String zipCode,
                             @RequestParam(value = "lang", required = false) String lang,
                             @RequestParam(value = "tab", required = false) String tab,
                             HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        areaService.update(id, city, zipCode);
        return dashboardRedirect(lang, defaultTab(tab, "areas"));
    }

    @PostMapping("/areas/delete")
    public String deleteArea(@RequestParam("id") Long id,
                             @RequestParam(value = "lang", required = false) String lang,
                             @RequestParam(value = "tab", required = false) String tab,
                             HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        areaService.delete(id);
        return dashboardRedirect(lang, defaultTab(tab, "areas"));
    }

    @PostMapping("/options")
    public String addOption(@RequestParam("type") String type,
                            @RequestParam("valueCode") String valueCode,
                            @RequestParam("labelEn") String labelEn,
                            @RequestParam("labelZh") String labelZh,
                            @RequestParam(value = "sortOrder", required = false) Integer sortOrder,
                            @RequestParam(value = "unitPrice", required = false) BigDecimal unitPrice,
                            @RequestParam(value = "lang", required = false) String lang,
                            @RequestParam(value = "tab", required = false) String tab,
                            HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        QuoteOptionType optionType = QuoteOptionType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        quoteOptionService.addOption(optionType, valueCode, labelEn, labelZh, sortOrder, unitPrice);
        return dashboardRedirect(lang, defaultTab(tab, "quote-options"));
    }

    @PostMapping("/options/update")
    public String updateOption(@RequestParam("id") Long id,
                               @RequestParam("type") String type,
                               @RequestParam("valueCode") String valueCode,
                               @RequestParam("labelEn") String labelEn,
                               @RequestParam("labelZh") String labelZh,
                               @RequestParam(value = "sortOrder", required = false) Integer sortOrder,
                               @RequestParam(value = "unitPrice", required = false) BigDecimal unitPrice,
                               @RequestParam(value = "lang", required = false) String lang,
                               @RequestParam(value = "tab", required = false) String tab,
                               HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        QuoteOptionType optionType = QuoteOptionType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        quoteOptionService.updateOption(id, optionType, valueCode, labelEn, labelZh, sortOrder, unitPrice);
        return dashboardRedirect(lang, defaultTab(tab, "quote-options"));
    }

    @PostMapping("/options/delete")
    public String deleteOption(@RequestParam("id") Long id,
                               @RequestParam(value = "lang", required = false) String lang,
                               @RequestParam(value = "tab", required = false) String tab,
                               HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        quoteOptionService.delete(id);
        return dashboardRedirect(lang, defaultTab(tab, "quote-options"));
    }

    @PostMapping("/service-items")
    public String addServiceItem(@RequestParam("titleEn") String titleEn,
                                 @RequestParam("titleZh") String titleZh,
                                 @RequestParam("descriptionEn") String descriptionEn,
                                 @RequestParam("descriptionZh") String descriptionZh,
                                 @RequestParam(value = "imageUrl", required = false) String imageUrl,
                                 @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                 @RequestParam(value = "sortOrder", required = false) Integer sortOrder,
                                 @RequestParam(value = "lang", required = false) String lang,
                                 @RequestParam(value = "tab", required = false) String tab,
                                 HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        String resolvedImage = resolveImagePath(imageFile, imageUrl, "");
        serviceItemService.add(titleEn, titleZh, descriptionEn, descriptionZh, resolvedImage, sortOrder);
        return dashboardRedirect(lang, defaultTab(tab, "services"));
    }

    @PostMapping("/service-items/update")
    public String updateServiceItem(@RequestParam("id") Long id,
                                    @RequestParam("titleEn") String titleEn,
                                    @RequestParam("titleZh") String titleZh,
                                    @RequestParam("descriptionEn") String descriptionEn,
                                    @RequestParam("descriptionZh") String descriptionZh,
                                    @RequestParam(value = "imageUrl", required = false) String imageUrl,
                                    @RequestParam(value = "existingImage", required = false) String existingImage,
                                    @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                    @RequestParam(value = "sortOrder", required = false) Integer sortOrder,
                                    @RequestParam(value = "active", required = false) Boolean active,
                                    @RequestParam(value = "lang", required = false) String lang,
                                    @RequestParam(value = "tab", required = false) String tab,
                                    HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        String resolvedImage = resolveImagePath(imageFile, imageUrl, existingImage);
        serviceItemService.update(id, titleEn, titleZh, descriptionEn, descriptionZh, resolvedImage, sortOrder, active == null || active);
        return dashboardRedirect(lang, defaultTab(tab, "services"));
    }

    @PostMapping("/service-items/delete")
    public String deleteServiceItem(@RequestParam("id") Long id,
                                    @RequestParam(value = "lang", required = false) String lang,
                                    @RequestParam(value = "tab", required = false) String tab,
                                    HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        serviceItemService.delete(id);
        return dashboardRedirect(lang, defaultTab(tab, "services"));
    }

    @PostMapping("/blogs")
    public String addBlog(@RequestParam("titleEn") String titleEn,
                          @RequestParam("titleZh") String titleZh,
                          @RequestParam("summaryEn") String summaryEn,
                          @RequestParam("summaryZh") String summaryZh,
                          @RequestParam("contentEn") String contentEn,
                          @RequestParam("contentZh") String contentZh,
                          @RequestParam(value = "coverImagePath", required = false) String coverImagePath,
                          @RequestParam(value = "coverImageFile", required = false) MultipartFile coverImageFile,
                          @RequestParam(value = "sortOrder", required = false) Integer sortOrder,
                          @RequestParam(value = "published", required = false) Boolean published,
                          @RequestParam(value = "lang", required = false) String lang,
                          @RequestParam(value = "tab", required = false) String tab,
                          HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        String resolvedCover = resolveImagePath(coverImageFile, coverImagePath, "");
        blogService.add(titleEn, titleZh, summaryEn, summaryZh, contentEn, contentZh, resolvedCover, sortOrder, published == null || published);
        return dashboardRedirect(lang, defaultTab(tab, "blogs"));
    }

    @PostMapping("/blogs/update")
    public String updateBlog(@RequestParam("id") Long id,
                             @RequestParam("titleEn") String titleEn,
                             @RequestParam("titleZh") String titleZh,
                             @RequestParam("summaryEn") String summaryEn,
                             @RequestParam("summaryZh") String summaryZh,
                             @RequestParam("contentEn") String contentEn,
                             @RequestParam("contentZh") String contentZh,
                             @RequestParam(value = "coverImagePath", required = false) String coverImagePath,
                             @RequestParam(value = "existingCover", required = false) String existingCover,
                             @RequestParam(value = "coverImageFile", required = false) MultipartFile coverImageFile,
                             @RequestParam(value = "sortOrder", required = false) Integer sortOrder,
                             @RequestParam(value = "published", required = false) Boolean published,
                             @RequestParam(value = "lang", required = false) String lang,
                             @RequestParam(value = "tab", required = false) String tab,
                             HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        String resolvedCover = resolveImagePath(coverImageFile, coverImagePath, existingCover);
        blogService.update(id, titleEn, titleZh, summaryEn, summaryZh, contentEn, contentZh, resolvedCover, sortOrder, published == null || published);
        return dashboardRedirect(lang, defaultTab(tab, "blogs"));
    }

    @PostMapping("/blogs/delete")
    public String deleteBlog(@RequestParam("id") Long id,
                             @RequestParam(value = "lang", required = false) String lang,
                             @RequestParam(value = "tab", required = false) String tab,
                             HttpSession session) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        blogService.delete(id);
        return dashboardRedirect(lang, defaultTab(tab, "blogs"));
    }

    @GetMapping("/quotes/export")
    public void exportQuotesCsv(HttpSession session, HttpServletResponse response) throws IOException {
        if (!isLoggedIn(session)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=quotes.csv");

        StringBuilder builder = new StringBuilder();
        builder.append("ID,Name,Email,Phone,City,Zip,AreaM2,Style,Budget,Amount,CreatedAt\n");
        for (QuoteRequest quote : quoteService.listAll()) {
            builder.append(quote.getId()).append(",")
                    .append(safe(quote.getName())).append(",")
                    .append(safe(quote.getEmail())).append(",")
                    .append(safe(quote.getPhone())).append(",")
                    .append(safe(quote.getCity())).append(",")
                    .append(safe(quote.getZipCode())).append(",")
                    .append(quote.getAreaM2()).append(",")
                    .append(safe(quote.getStyle())).append(",")
                    .append(safe(quote.getBudgetRange())).append(",")
                    .append(quote.getQuoteAmount()).append(",")
                    .append(quote.getCreatedAt())
                    .append("\n");
        }

        response.getWriter().write(builder.toString());
        response.getWriter().flush();
    }

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("admin") != null;
    }

    private String safe(String value) {
        return value == null ? "" : value.replace(",", " ");
    }

    private String dashboardRedirect(String lang, String tab) {
        StringBuilder target = new StringBuilder("redirect:/admin/dashboard");
        boolean hasQuery = false;
        if (lang != null && !lang.isBlank()) {
            target.append("?lang=").append(lang);
            hasQuery = true;
        }
        if (tab != null && !tab.isBlank()) {
            target.append(hasQuery ? "&" : "?").append("tab=").append(tab);
        }
        return target.toString();
    }

    private String defaultTab(String tab, String fallback) {
        return (tab == null || tab.isBlank()) ? fallback : tab;
    }

    private String resolveImagePath(MultipartFile file, String manualPath, String existingPath) {
        if (file != null && !file.isEmpty()) {
            return fileStorageService.storeImage(file);
        }
        if (manualPath != null && !manualPath.isBlank()) {
            return manualPath.trim();
        }
        if (existingPath != null && !existingPath.isBlank()) {
            return existingPath.trim();
        }
        return "";
    }
}
