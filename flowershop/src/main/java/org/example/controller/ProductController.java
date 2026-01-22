package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.Product;
import org.example.repository.ProductRepository;
import org.example.service.ProductService;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {

    private final ProductService service;
    private final ProductRepository productRepository;


    @GetMapping
    public Map<String, Object> getAllProducts(
            @RequestParam(name = "search", required = false, defaultValue = "") String search,
            @RequestParam(name = "sort", required = false, defaultValue = "default") String sort,
            @RequestParam(name = "page", required = false, defaultValue = "1") String pageStr,
            @RequestParam(name = "limit", required = false, defaultValue = "8") String limitStr
    )
    {
        System.out.println("👉 [GET] /api/products — search=" + search + ", sort=" + sort +
                ", page=" + pageStr + ", limit=" + limitStr);

        int page = 1;
        int limit = 8;
        try {
            page = Integer.parseInt(pageStr);
            limit = Integer.parseInt(limitStr);
        } catch (NumberFormatException e) {
            System.out.println("⚠️ Pogrešan format broja za page ili limit — koristi default vrednosti.");
        }

        if (page < 1) page = 1;
        if (limit < 1) limit = 8;


        Sort sorting = Sort.unsorted();
        switch (sort) {
            case "price_asc" -> sorting = Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> sorting = Sort.by(Sort.Direction.DESC, "price");
            case "name_asc" -> sorting = Sort.by(Sort.Direction.ASC, "name");
            case "name_desc" -> sorting = Sort.by(Sort.Direction.DESC, "name");
        }

        Pageable pageable = PageRequest.of(page - 1, limit, sorting);
        Page<Product> productPage = productRepository.findAll(pageable);


        List<Product> filtered = productPage.getContent();
        if (!search.isBlank()) {
            filtered = filtered.stream()
                    .filter(p -> p.getName() != null &&
                            p.getName().toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        }


        return Map.of(
                "products", filtered,
                "currentPage", page,
                "totalPages", productPage.getTotalPages(),
                "totalItems", productPage.getTotalElements()
        );
    }

    /**
     *  Vrati proizvode po kategoriji
     */
    @GetMapping("/category/{categoryId}")
    public Map<String, Object> getProductsByCategory(
            @PathVariable(name = "categoryId") Long categoryId,
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "limit", required = false, defaultValue = "8") int limit
    ) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);

        return Map.of(
                "products", productPage.getContent(),
                "currentPage", page,
                "totalPages", productPage.getTotalPages(),
                "totalItems", productPage.getTotalElements()
        );
    }




    @GetMapping("/{id}")
    public Product getProductById(@PathVariable("id") Long id) {
        System.out.println("🔍 [GET] /api/products/" + id);
        return service.getProductById(id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Product createProduct(@RequestBody Product product) {
        System.out.println("🆕 [POST] /api/products — kreiranje proizvoda");
        return service.createProduct(product);
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Product updateProduct(@PathVariable("id") Long id, @RequestBody Product product) {
        System.out.println("✏️ [PUT] /api/products/" + id);
        return service.updateProduct(id, product);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteProduct(@PathVariable("id") Long id) {
        System.out.println("🗑️ [DELETE] /api/products/" + id);
        service.deleteProduct(id);
    }
}
