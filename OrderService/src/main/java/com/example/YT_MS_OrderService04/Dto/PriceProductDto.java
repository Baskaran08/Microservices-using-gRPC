package com.example.YT_MS_OrderService04.Dto;

import com.example.ProductResponse;

public record PriceProductDto(long id, String name, double price) {
    public static PriceProductDto from(ProductResponse proto) {
        return new PriceProductDto(proto.getId(), proto.getName(), proto.getPrice());
    }
}
