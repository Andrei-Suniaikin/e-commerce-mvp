package org.andrew.pet_task.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.andrew.pet_task.dto.SearchResponse;
import org.andrew.pet_task.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "https://e-commerce-front-eta.vercel.app/")
@Slf4j
public class ProductController {
    private final ProductService productService;

    @GetMapping("/get_products")
    public ResponseEntity<SearchResponse> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<String> brands,
            @RequestParam(required = false) List<String> categories,
            @PageableDefault(size=20) Pageable pageable
    ){
        log.info("Search products request: {}", query);
        return new ResponseEntity<>(productService.search(query, brands, categories, pageable), HttpStatus.OK);
    }
}
