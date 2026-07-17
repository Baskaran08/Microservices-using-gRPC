package com.example.YT_MS_OrderService04.Controller;

import java.util.List;

import com.example.ProductResponse;
import com.example.YT_MS_OrderService04.Dto.OrderRequestDTO;
import com.example.YT_MS_OrderService04.Dto.PriceProductDto;
import com.example.YT_MS_OrderService04.Dto.TotalOrderSummaryDTO;
import com.example.YT_MS_OrderService04.Service.ProductService;
import com.example.YT_MS_OrderService04.Service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.YT_MS_OrderService04.Dto.OrderResponseDto;
import com.example.YT_MS_OrderService04.Model.Order;
import com.example.YT_MS_OrderService04.Repository.OrderRepostitory;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/orders")
public class OrderController {

	
	@Autowired
	private OrderRepostitory orderRepostitory;

    @Autowired
    private ProductService productService;
	
	@Autowired
	private WebClient.Builder webClientBuilder;

    @Autowired
    private StorageService storageService;
	

	
	//create a method to  place order
	
	@PostMapping("/placeOrder")
	public ResponseEntity<OrderResponseDto> placeOrder(@RequestBody Order order){
		
//		//fetch product details from product service
//		return webClientBuilder
//                .build()
//                .get()
//                .uri("http://PRODUCT-SERVICE/products/"+order.getProductId()).retrieve()
//				.bodyToMono(ProductDto.class).map(productDto->{
//					OrderResponseDto responseDto=new OrderResponseDto();
//
//					responseDto.setProductId(order.getProductId());
//					responseDto.setQuantity(order.getQuantity());
//
//					//set product details
//
//					responseDto.setProductName(productDto.getName());
//					responseDto.setProductPrice(productDto.getPrice());
//					responseDto.setTotalPrice(order.getQuantity()*productDto.getPrice());
//
//
//					//save order details to DB
//					orderRepostitory.save(order);
//					responseDto.setOrderId(order.getId());
//					return ResponseEntity.ok(responseDto);
//				});

        ProductResponse productResponse=productService.getProduct(order.getProductId());
        orderRepostitory.save(order);
        OrderResponseDto responseDto=OrderResponseDto.builder().orderId(order.getId())
                .productName(productResponse.getName())
                .productPrice(productResponse.getPrice())
                .productId(productResponse.getId())
                .quantity(order.getQuantity())
                .totalPrice(order.getQuantity()*productResponse.getPrice()).build();

        // SAVING TO MINIO SERVER

        responseDto = storageService.saveInvoice(responseDto);

        return ResponseEntity.ok(responseDto);
	}
	
	//get all orders
	
	@GetMapping
	public List<Order> getAllOrders(){
		return orderRepostitory.findAll();
	}


//    get Products less than price

    @GetMapping(value = "/products/{price}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<PriceProductDto> getProductsLessThanPrice(@PathVariable double price) {
        return productService.getProductsLessThanPrice(price);
    }

    // get total order summary

    @PostMapping("/checkTotalOrder")
    public TotalOrderSummaryDTO getTotalOrderSummary(@RequestBody List<OrderRequestDTO> orders) throws InterruptedException {
        return productService.getTotalOrderSummary(orders);
    }

    //get all products

	@PostMapping(value="/getAllProducts",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<PriceProductDto> getAllProducts(@RequestBody List<OrderRequestDTO> orders) {
        return productService.getAllProducts(orders);

    }
}
