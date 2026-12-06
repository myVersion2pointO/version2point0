package com.orderService.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderLineItemsDto {
    private Long id;      // change long -> Long
    private String skuCode;
    private Double price; // change double -> Double
    private Integer quantity; // change int -> Integer
}
