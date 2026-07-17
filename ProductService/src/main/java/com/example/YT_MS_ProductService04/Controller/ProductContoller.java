package com.example.YT_MS_ProductService04.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.YT_MS_ProductService04.Model.Product;
import com.example.YT_MS_ProductService04.Repository.ProductRepository;

@RestController
@RequestMapping("/products")
public class ProductContoller {

	@Autowired
	private ProductRepository productRepository;
	
	
	//create a product
	@PostMapping
	public Product addProduct(@RequestBody Product product) {
		return productRepository.save(product);
	}
	
	//get all products 
	@GetMapping
	public List<Product> getAllProducts(){
		return productRepository.findAll();
	}
	
	//get product by id
	
	@GetMapping("/{productId}")
	public ResponseEntity<Product> getProductById(@PathVariable("productId") Long productId){
		Product product=productRepository.findById(productId).orElseThrow(()->new RuntimeException("product not found with ID "+productId));
		return ResponseEntity.ok(product);
	}
}
