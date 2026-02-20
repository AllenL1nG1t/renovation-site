package com.renovation.site.repository;

import com.renovation.site.model.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByActiveTrueOrderBySortOrderAscIdAsc();
    long countByActiveTrue();
}
