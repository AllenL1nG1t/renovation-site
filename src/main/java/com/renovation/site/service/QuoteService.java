package com.renovation.site.service;

import com.renovation.site.dto.QuoteRequestForm;
import com.renovation.site.model.QuoteOptionType;
import com.renovation.site.model.QuoteRequest;
import com.renovation.site.repository.QuoteRequestRepository;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
public class QuoteService {

    private final QuoteRequestRepository quoteRepository;
    private final QuoteOptionService quoteOptionService;

    public QuoteService(QuoteRequestRepository quoteRepository, QuoteOptionService quoteOptionService) {
        this.quoteRepository = quoteRepository;
        this.quoteOptionService = quoteOptionService;
    }

    public QuoteRequest createQuote(QuoteRequestForm form) {
        Locale locale = LocaleContextHolder.getLocale();
        BigDecimal unitPrice = quoteOptionService.resolveStyleUnitPrice(form.getStyle());
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(form.getAreaM2()))
                .setScale(2, RoundingMode.HALF_UP);

        QuoteRequest request = new QuoteRequest();
        request.setName(form.getName().trim());
        request.setEmail(form.getEmail().trim());
        request.setPhone(form.getPhone() == null ? "" : form.getPhone().trim());
        request.setAddress(form.getAddress().trim());
        request.setCity(form.getCity().trim());
        request.setZipCode(form.getZipCode().trim());
        request.setAreaM2(form.getAreaM2());
        request.setStyle(quoteOptionService.resolveLabel(QuoteOptionType.STYLE, form.getStyle(), locale));
        request.setBudgetRange(quoteOptionService.resolveLabel(QuoteOptionType.BUDGET, form.getBudgetRange(), locale));
        request.setQuoteAmount(total);
        request.setDetailsText("Estimated unit price: " + unitPrice + " per m2, including standard materials and construction.");

        return quoteRepository.save(request);
    }

    public List<QuoteRequest> listAll() {
        return quoteRepository.findAll();
    }
}
