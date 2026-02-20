package com.renovation.site.controller;

import com.renovation.site.dto.ContactForm;
import com.renovation.site.dto.BlogPostView;
import com.renovation.site.dto.QuoteRequestForm;
import com.renovation.site.model.QuoteOptionType;
import com.renovation.site.model.QuoteRequest;
import com.renovation.site.service.BlogService;
import com.renovation.site.service.ContactService;
import com.renovation.site.service.QuoteOptionService;
import com.renovation.site.service.QuoteService;
import com.renovation.site.service.ServiceAreaService;
import com.renovation.site.service.ServiceItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Locale;
import java.util.List;

@Controller
public class SiteController {

    private final QuoteService quoteService;
    private final QuoteOptionService quoteOptionService;
    private final ServiceAreaService serviceAreaService;
    private final ContactService contactService;
    private final ServiceItemService serviceItemService;
    private final BlogService blogService;

    @Value("${google.maps.api-key:}")
    private String googleMapsApiKey;

    public SiteController(QuoteService quoteService,
                          QuoteOptionService quoteOptionService,
                          ServiceAreaService serviceAreaService,
                          ContactService contactService,
                          ServiceItemService serviceItemService,
                          BlogService blogService) {
        this.quoteService = quoteService;
        this.quoteOptionService = quoteOptionService;
        this.serviceAreaService = serviceAreaService;
        this.contactService = contactService;
        this.serviceItemService = serviceItemService;
        this.blogService = blogService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/services")
    public String services(Model model, Locale locale) {
        model.addAttribute("serviceItems", serviceItemService.listActiveForSite(locale));
        return "services";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/blog")
    public String blog(Model model, Locale locale) {
        List<BlogPostView> posts = blogService.listPublished(locale);
        model.addAttribute("posts", posts);
        return "blog";
    }

    @GetMapping("/blog/{id}")
    public String blogDetail(@PathVariable("id") Long id, Model model, Locale locale) {
        BlogPostView post = blogService.findPublished(id, locale);
        if (post == null) {
            return "redirect:/blog";
        }
        model.addAttribute("post", post);
        return "blog-detail";
    }

    @GetMapping("/quote")
    public String quote(Model model, Locale locale) {
        model.addAttribute("quoteForm", new QuoteRequestForm());
        model.addAttribute("styleOptions", quoteOptionService.listActiveForQuote(QuoteOptionType.STYLE, locale));
        model.addAttribute("budgetOptions", quoteOptionService.listActiveForQuote(QuoteOptionType.BUDGET, locale));
        model.addAttribute("googleMapsApiKey", googleMapsApiKey == null ? "" : googleMapsApiKey.trim());
        model.addAttribute("googleMapsEnabled", googleMapsApiKey != null && !googleMapsApiKey.isBlank());
        return "quote";
    }

    @PostMapping("/quote")
    public String submitQuote(@Valid @ModelAttribute("quoteForm") QuoteRequestForm form,
                              BindingResult bindingResult,
                              Model model,
                              Locale locale) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("styleOptions", quoteOptionService.listActiveForQuote(QuoteOptionType.STYLE, locale));
            model.addAttribute("budgetOptions", quoteOptionService.listActiveForQuote(QuoteOptionType.BUDGET, locale));
            model.addAttribute("googleMapsApiKey", googleMapsApiKey == null ? "" : googleMapsApiKey.trim());
            model.addAttribute("googleMapsEnabled", googleMapsApiKey != null && !googleMapsApiKey.isBlank());
            return "quote";
        }
        boolean covered = serviceAreaService.isCovered(form.getCity(), form.getZipCode());
        if (!covered) {
            model.addAttribute("notCovered", true);
            model.addAttribute("styleOptions", quoteOptionService.listActiveForQuote(QuoteOptionType.STYLE, locale));
            model.addAttribute("budgetOptions", quoteOptionService.listActiveForQuote(QuoteOptionType.BUDGET, locale));
            model.addAttribute("googleMapsApiKey", googleMapsApiKey == null ? "" : googleMapsApiKey.trim());
            model.addAttribute("googleMapsEnabled", googleMapsApiKey != null && !googleMapsApiKey.isBlank());
            return "quote";
        }

        QuoteRequest quote = quoteService.createQuote(form);
        model.addAttribute("quoteResult", quote);
        return "quote-result";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("contactForm", new ContactForm());
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@Valid @ModelAttribute("contactForm") ContactForm form,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            return "contact";
        }
        contactService.send(form);
        model.addAttribute("sent", true);
        model.addAttribute("contactForm", new ContactForm());
        return "contact";
    }
}
