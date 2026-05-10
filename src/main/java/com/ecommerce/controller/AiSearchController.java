package com.ecommerce.controller;

import com.ecommerce.dto.request.AiSearchRequest;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.service.AiSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiSearchController {
    private final AiSearchService aiSearchService;

    @PostMapping("/search")
    public ResponseEntity<Page<ProductResponse>> search(@Valid @RequestBody AiSearchRequest request,
                                                        Pageable pageable) {
        return ResponseEntity.ok(aiSearchService.searchByNaturalLanguage(request.getQuery(), pageable));
    }
}
