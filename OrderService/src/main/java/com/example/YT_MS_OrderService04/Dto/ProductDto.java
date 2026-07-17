package com.example.YT_MS_OrderService04.Dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProductDto {

	
	private Long id;
	private String name;
	private double price;

    public ProductDto(Long id, String name, double price) {
		super();
		this.id = id;
		this.name = name;
		this.price = price;
	}
	public ProductDto() {
		super();
	}
	
}
