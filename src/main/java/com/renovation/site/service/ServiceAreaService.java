package com.renovation.site.service;

import com.renovation.site.model.ServiceArea;
import com.renovation.site.repository.ServiceAreaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceAreaService {

    private final ServiceAreaRepository areaRepository;

    public ServiceAreaService(ServiceAreaRepository areaRepository) {
        this.areaRepository = areaRepository;
    }

    public boolean isCovered(String city, String zipCode) {
        return areaRepository.existsByCityIgnoreCaseAndActiveTrue(city.trim())
                || areaRepository.existsByZipCodeAndActiveTrue(zipCode.trim());
    }

    public List<ServiceArea> listAll() {
        return areaRepository.findAll();
    }

    public ServiceArea add(String city, String zipCode) {
        ServiceArea area = new ServiceArea();
        area.setCity(city.trim());
        area.setZipCode(zipCode.trim());
        area.setActive(true);
        return areaRepository.save(area);
    }

    public ServiceArea update(Long id, String city, String zipCode) {
        ServiceArea area = areaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service area not found: " + id));
        area.setCity(city.trim());
        area.setZipCode(zipCode.trim());
        return areaRepository.save(area);
    }

    public void delete(Long id) {
        areaRepository.deleteById(id);
    }
}
