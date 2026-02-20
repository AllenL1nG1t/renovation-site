package com.renovation.site.service;

import com.renovation.site.dto.QuoteOptionView;
import com.renovation.site.model.QuoteOption;
import com.renovation.site.model.QuoteOptionType;
import com.renovation.site.repository.QuoteOptionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class QuoteOptionService {

    private final QuoteOptionRepository quoteOptionRepository;

    public QuoteOptionService(QuoteOptionRepository quoteOptionRepository) {
        this.quoteOptionRepository = quoteOptionRepository;
    }

    public List<QuoteOptionView> listActiveForQuote(QuoteOptionType type, Locale locale) {
        boolean zh = isZh(locale);
        return quoteOptionRepository.findByOptionTypeAndActiveTrueOrderBySortOrderAscIdAsc(type).stream()
                .map(option -> new QuoteOptionView(option.getValueCode(), zh ? option.getLabelZh() : option.getLabelEn()))
                .toList();
    }

    public List<QuoteOption> listAllForAdmin(QuoteOptionType type) {
        return quoteOptionRepository.findByOptionTypeOrderBySortOrderAscIdAsc(type);
    }

    public QuoteOption addOption(QuoteOptionType type,
                                 String valueCode,
                                 String labelEn,
                                 String labelZh,
                                 Integer sortOrder,
                                 BigDecimal unitPrice) {
        QuoteOption option = new QuoteOption();
        option.setOptionType(type);
        option.setValueCode(valueCode.trim());
        option.setLabelEn(labelEn.trim());
        option.setLabelZh(labelZh.trim());
        option.setSortOrder(sortOrder == null ? 0 : sortOrder);
        option.setUnitPrice(type == QuoteOptionType.STYLE ? unitPrice : null);
        option.setActive(true);
        return quoteOptionRepository.save(option);
    }

    public QuoteOption updateOption(Long id,
                                    QuoteOptionType type,
                                    String valueCode,
                                    String labelEn,
                                    String labelZh,
                                    Integer sortOrder,
                                    BigDecimal unitPrice) {
        QuoteOption option = quoteOptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quote option not found: " + id));
        option.setOptionType(type);
        option.setValueCode(valueCode.trim());
        option.setLabelEn(labelEn.trim());
        option.setLabelZh(labelZh.trim());
        option.setSortOrder(sortOrder == null ? 0 : sortOrder);
        option.setUnitPrice(type == QuoteOptionType.STYLE ? unitPrice : null);
        return quoteOptionRepository.save(option);
    }

    public void delete(Long id) {
        quoteOptionRepository.deleteById(id);
    }

    public BigDecimal resolveStyleUnitPrice(String styleValueCode) {
        Optional<QuoteOption> styleOption = quoteOptionRepository
                .findFirstByOptionTypeAndValueCodeIgnoreCaseAndActiveTrue(QuoteOptionType.STYLE, styleValueCode == null ? "" : styleValueCode.trim());
        if (styleOption.isPresent() && styleOption.get().getUnitPrice() != null) {
            return styleOption.get().getUnitPrice();
        }
        return BigDecimal.valueOf(920);
    }

    public String resolveLabel(QuoteOptionType type, String valueCode, Locale locale) {
        Optional<QuoteOption> option = quoteOptionRepository
                .findFirstByOptionTypeAndValueCodeIgnoreCaseAndActiveTrue(type, valueCode == null ? "" : valueCode.trim());
        if (option.isEmpty()) {
            return valueCode == null ? "" : valueCode.trim();
        }
        return isZh(locale) ? option.get().getLabelZh() : option.get().getLabelEn();
    }

    private boolean isZh(Locale locale) {
        return locale != null && locale.getLanguage().toLowerCase().startsWith("zh");
    }
}
