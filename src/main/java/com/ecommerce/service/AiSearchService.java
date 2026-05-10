package com.ecommerce.service;

import com.ecommerce.ai.GeminiAiClient;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiSearchService {
    private final GeminiAiClient geminiClient;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Page<ProductResponse> searchByNaturalLanguage(String query, Pageable pageable) {
        String jsonFilters = geminiClient.convertQueryToFilters(query);
        log.info("AI returned filters: {}", jsonFilters);
        Specification<Product> spec = buildSpecification(jsonFilters);
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        return productPage.map(this::toResponse);
    }

    private Specification<Product> buildSpecification(String jsonFilters) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            try {
                JsonNode filters = objectMapper.readTree(jsonFilters);
                if (filters.has("category")) {
                    String categoryName = filters.get("category").asText();
                    predicates.add(cb.equal(root.get("category").get("name"), categoryName));
                }
                if (filters.has("keyword")) {
                    String keyword = "%" + filters.get("keyword").asText() + "%";
                    predicates.add(cb.or(
                            cb.like(cb.lower(root.get("name")), keyword.toLowerCase()),
                            cb.like(cb.lower(root.get("description")), keyword.toLowerCase())
                    ));
                }
                if (filters.has("minPrice")) {
                    BigDecimal min = BigDecimal.valueOf(filters.get("minPrice").asDouble());
                    predicates.add(cb.greaterThanOrEqualTo(root.get("price"), min));
                }
                if (filters.has("maxPrice")) {
                    BigDecimal max = BigDecimal.valueOf(filters.get("maxPrice").asDouble());
                    predicates.add(cb.lessThanOrEqualTo(root.get("price"), max));
                }
            } catch (Exception e) {
                log.error("Error parsing AI JSON filters", e);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .description(p.getDescription())
                .price(p.getPrice())
                .stockQuantity(p.getStockQuantity())
                .categoryName(p.getCategory().getName())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
