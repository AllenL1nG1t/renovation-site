package com.renovation.site.repository;

import com.renovation.site.model.QuoteOption;
import com.renovation.site.model.QuoteOptionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuoteOptionRepository extends JpaRepository<QuoteOption, Long> {
    List<QuoteOption> findByOptionTypeAndActiveTrueOrderBySortOrderAscIdAsc(QuoteOptionType optionType);
    List<QuoteOption> findByOptionTypeOrderBySortOrderAscIdAsc(QuoteOptionType optionType);
    long countByOptionType(QuoteOptionType optionType);
    Optional<QuoteOption> findFirstByOptionTypeAndValueCodeIgnoreCaseAndActiveTrue(QuoteOptionType optionType, String valueCode);
}
