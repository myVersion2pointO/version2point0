package com.orderService.service;

import com.orderService.dto.InventoryResponse;
import com.orderService.dto.OrderLineItemsDto;
import com.orderService.dto.OrderRequest;
import com.orderService.model.Order;
import com.orderService.model.OrderLineItems;
import com.orderService.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private  final WebClient.Builder webClientBuilder;
    public String placeOrder(OrderRequest orderRequest) {
        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDto()
                .stream().map(this::mapToDto).toList();
        order.setOrderLineItemsList(orderLineItems);

        List<String> skuCodes = order.getOrderLineItemsList()
                .stream()
                .map(OrderLineItems::getSkuCode)
                .toList();

/*//call the inventoryService item is in stock or not
        InventoryResponse[] inventoryResponseArray = webClientBuilder.build().get()
                .uri("http://inventory-service/api/inventory",uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .block();
    boolean allProductsInStock =   Arrays.stream(inventoryResponseArray).allMatch(InventoryResponse ::isInStock);
        if (allProductsInStock) {
            orderRepository.save(order);
            Map<String, String> response = new HashMap<>();
            response.put("message", "order placed successfully");
            return response;
        }else {
            throw new IllegalArgumentException("product is not in stock ,try again later");
        }

    }*/
        InventoryResponse[] inventoryResponseArray = webClientBuilder.build().get()
                .uri("http://inventory-service/api/inventory",
                        uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .block();

// ✅ Handle null response
        if (inventoryResponseArray == null) {
            throw new RuntimeException("Inventory service not responding");
        }
        boolean allProductsInStock = Arrays.stream(inventoryResponseArray)
                .allMatch(InventoryResponse::isInStock);
        Map<String, String> response = new HashMap<>();
        if (allProductsInStock) {
            orderRepository.save(order);
            response.put("message", "order placed successfully");
            response.put("status", "SUCCESS");
        } else {
            response.put("message", "Product is not in stock");
            response.put("status", "FAILED");
        }
        return response.toString();
    }

    private OrderLineItems mapToDto(OrderLineItemsDto orderLineItemsDto)
    {
        OrderLineItems orderLineItems = new OrderLineItems();
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        orderLineItems.setQuantity(orderLineItemsDto.getQuantity());
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());
        return orderLineItems;
    }
}
