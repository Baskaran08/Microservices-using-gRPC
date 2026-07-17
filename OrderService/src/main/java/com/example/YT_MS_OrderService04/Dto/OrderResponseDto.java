package com.example.YT_MS_OrderService04.Dto;

import lombok.*;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDto {

	private Long orderId;
	private Long productId;
	private int quantity;
	private double totalPrice;
	
	//product details
	
	private String productName;
	private double productPrice;

    // download url
    private String url;


	
}
