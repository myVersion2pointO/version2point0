package com.productService.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(value="product")
@NoArgsConstructor
@Builder
@Data
@AllArgsConstructor
public class Product {
    @Id
    private String id ;
    private String name;
    private String description;
    private long price;
}
