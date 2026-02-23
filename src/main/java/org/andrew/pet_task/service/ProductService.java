package org.andrew.pet_task.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.andrew.pet_task.dto.SearchResponse;
import org.andrew.pet_task.entity.Category;
import org.andrew.pet_task.entity.Product;
import org.andrew.pet_task.repository.ProductRepository;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    private final ProductRepository productRepository;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public SearchResponse search(String queryText, List<String> brands, List<String> categories, Pageable pageable) {
        Specification<Product> productSpec = Specification.allOf();

        productSpec = productSpec.and((root, query, cb) -> {
            if (Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType())) {
                return null;
            }
            root.fetch("brand", JoinType.LEFT);
            return null;
        });

        if (queryText != null && !queryText.isEmpty()) {
            productSpec = productSpec.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + queryText.toLowerCase() + "%")
            );
        }

        if (brands != null && !brands.isEmpty()) {
            productSpec = productSpec.and((root, query, criteriaBuilder) ->
                    root.get("brand").get("name").in(brands));
        }

        if (categories != null && !categories.isEmpty()) {
            productSpec = productSpec.and((root, query, criteriaBuilder) -> {
                query.distinct(true);
                return root.join("categories").get("name").in(categories);
            });
        }

        Page<Product> productPage = productRepository.findAll(productSpec, pageable);
        log.info("Search finished. Found {} products for query: '{}'", productPage.getTotalElements(), queryText);

        productPage.getContent().forEach(product -> Hibernate.initialize(product.getCategories()));

        return new SearchResponse(
                productPage.getContent(),
                getBrandsFacets(queryText, categories),
                getCategoriesFacets(queryText, brands),
                productPage.getTotalElements()
        );
    }

    private Map<String, Long> getBrandsFacets(String queryText, List<String> categories) {
        log.info("Getting brands facets for query: {}", queryText);
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> criteriaQuery = criteriaBuilder.createTupleQuery();
        Root<Product> root = criteriaQuery.from(Product.class);

        criteriaQuery.multiselect(
                root.get("brand").get("name"),
                criteriaBuilder.count(root)
        );

        List<Predicate> predicates = new ArrayList<>();
        if (queryText != null && !queryText.isEmpty()) {
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + queryText.toLowerCase() + "%"));
        }
        if (categories != null && !categories.isEmpty()) {
            predicates.add(root.join("categories").get("name").in(categories));
        }
        criteriaQuery.where(predicates.toArray(new Predicate[0]));

        criteriaQuery.groupBy(root.get("brand").get("name"));

        return entityManager.createQuery(criteriaQuery).getResultList().stream()
                .collect(Collectors.toMap(
                        t -> t.get(0, String.class),
                        t -> t.get(1, Long.class))
                );
    }

    private Map<String, Long> getCategoriesFacets(String queryText, List<String> brands) {
        log.info("Getting categories facets for query: {}", queryText);
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> criteriaQuery = criteriaBuilder.createTupleQuery();
        Root<Product> root = criteriaQuery.from(Product.class);

        Join<Product, Category> categoryJoin = root.join("categories");

        criteriaQuery.multiselect(
                categoryJoin.get("name"),
                criteriaBuilder.count(root)
        );
        List<Predicate> predicates = new ArrayList<>();
        if (queryText != null && !queryText.isEmpty()) {
            predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + queryText.toLowerCase() + "%"));
        }

        if (brands != null && !brands.isEmpty()) {
            predicates.add(root.get("brand").get("name").in(brands));
        }

        criteriaQuery.where(predicates.toArray(new Predicate[0]));
        criteriaQuery.groupBy(categoryJoin.get("name"));

        return entityManager.createQuery(criteriaQuery).getResultList().stream()
                .collect(Collectors.toMap(
                        t -> t.get(0, String.class),
                        t -> t.get(1, Long.class))
                );
    }
}
