package com.renovation.site.service;

import com.renovation.site.dto.ServiceItemView;
import com.renovation.site.model.ServiceItem;
import com.renovation.site.repository.ServiceItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    public ServiceItemService(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    public List<ServiceItemView> listActiveForSite(Locale locale) {
        boolean zh = isZh(locale);
        return serviceItemRepository.findByActiveTrueOrderBySortOrderAscIdAsc().stream()
                .map(item -> new ServiceItemView(
                        item.getId(),
                        zh ? item.getTitleZh() : item.getTitleEn(),
                        zh ? item.getDescriptionZh() : item.getDescriptionEn(),
                        item.getImageUrl()
                ))
                .toList();
    }

    public List<ServiceItem> listAllForAdmin() {
        return serviceItemRepository.findAll().stream()
                .sorted((a, b) -> {
                    int sortCmp = Integer.compare(a.getSortOrder(), b.getSortOrder());
                    if (sortCmp != 0) {
                        return sortCmp;
                    }
                    return Long.compare(a.getId(), b.getId());
                })
                .toList();
    }

    public ServiceItem add(String titleEn,
                           String titleZh,
                           String descriptionEn,
                           String descriptionZh,
                           String imageUrl,
                           Integer sortOrder) {
        ServiceItem item = new ServiceItem();
        item.setTitleEn(titleEn.trim());
        item.setTitleZh(titleZh.trim());
        item.setDescriptionEn(descriptionEn.trim());
        item.setDescriptionZh(descriptionZh.trim());
        item.setImageUrl(imageUrl.trim());
        item.setSortOrder(sortOrder == null ? 0 : sortOrder);
        item.setActive(true);
        return serviceItemRepository.save(item);
    }

    public ServiceItem update(Long id,
                              String titleEn,
                              String titleZh,
                              String descriptionEn,
                              String descriptionZh,
                              String imageUrl,
                              Integer sortOrder,
                              boolean active) {
        ServiceItem item = serviceItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service item not found: " + id));
        item.setTitleEn(titleEn.trim());
        item.setTitleZh(titleZh.trim());
        item.setDescriptionEn(descriptionEn.trim());
        item.setDescriptionZh(descriptionZh.trim());
        item.setImageUrl(imageUrl == null ? "" : imageUrl.trim());
        item.setSortOrder(sortOrder == null ? 0 : sortOrder);
        item.setActive(active);
        return serviceItemRepository.save(item);
    }

    public void delete(Long id) {
        serviceItemRepository.deleteById(id);
    }

    private boolean isZh(Locale locale) {
        return locale != null && locale.getLanguage().toLowerCase().startsWith("zh");
    }
}
