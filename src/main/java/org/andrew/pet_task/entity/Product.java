package org.andrew.pet_task.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="products")
@Getter
@Setter
public class Product {
    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @JoinColumn(name = "brand_id", referencedColumnName = "id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Brand brand;

    @Column(name = "created_at")
    private LocalDateTime createdAt =  LocalDateTime.now();

    @ManyToMany
    @JoinTable(name = "product_categories",
    joinColumns = @JoinColumn(name = "product_id"),
    inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    @BatchSize(size = 20)
    private Set<Category> categories = new HashSet<>();

    private String image;
}
