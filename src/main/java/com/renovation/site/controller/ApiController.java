package com.renovation.site.controller;

import com.renovation.site.dto.QuoteRequestForm;
import com.renovation.site.model.QuoteRequest;
import com.renovation.site.service.QuoteService;
import com.renovation.site.service.ServiceAreaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ServiceAreaService serviceAreaService;
    private final QuoteService quoteService;

    public ApiController(ServiceAreaService serviceAreaService, QuoteService quoteService) {
        this.serviceAreaService = serviceAreaService;
        this.quoteService = quoteService;
    }

    @PostMapping("/quotes/check-area")
    public Map<String, Object> checkArea(@RequestParam("city") String city, @RequestParam("zipCode") String zipCode) {
        boolean covered = serviceAreaService.isCovered(city, zipCode);
        Map<String, Object> result = new HashMap<>();
        result.put("covered", covered);
        result.put("message", covered ? "当前区域可服务" : "抱歉，当前区域暂未覆盖");
        return result;
    }

    @PostMapping("/quotes/generate")
    public ResponseEntity<?> generate(@Valid @RequestBody QuoteRequestForm form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of("error", "参数校验失败"));
        }
        if (!serviceAreaService.isCovered(form.getCity(), form.getZipCode())) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("error", "区域不在服务范围"));
        }
        QuoteRequest quote = quoteService.createQuote(form);
        return ResponseEntity.ok(Map.of(
                "id", quote.getId(),
                "amount", quote.getQuoteAmount(),
                "details", quote.getDetailsText()
        ));
    }
}
