package com.renovation.site.repository;

import com.renovation.site.model.ServiceArea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceAreaRepository extends JpaRepository<ServiceArea, Long> {
    boolean existsByCityIgnoreCaseAndActiveTrue(String city);
    boolean existsByZipCodeAndActiveTrue(String zipCode);
    List<ServiceArea> findByActiveTrueOrderByCityAscZipCodeAsc();
}
