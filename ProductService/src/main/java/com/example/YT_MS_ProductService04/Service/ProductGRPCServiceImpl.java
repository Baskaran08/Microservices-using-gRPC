package com.example.YT_MS_ProductService04.Service;


import com.example.*;
import com.example.YT_MS_ProductService04.Model.Product;
import com.example.YT_MS_ProductService04.Repository.ProductRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.grpc.server.service.GrpcService;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@GrpcService
public class ProductGRPCServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    @Autowired
    private  ProductRepository productRepository;

    // UNARY
    @Override
    public void getProductById(ProductRequest request, StreamObserver<ProductResponse> responseObserver) {
        System.out.println("REACHABLE");
        long id=request.getId();
        Product product=productRepository.findById(id).orElseThrow(()->new RuntimeException("Product Id not found"));
        ProductResponse productResponse= ProductResponse.newBuilder().setId(product.getId())
                .setName(product.getName())
                .setPrice(product.getPrice())
                .build();
        responseObserver.onNext(productResponse);
        responseObserver.onCompleted();

    }

    // SERVER STREAMING
    @Override
    public void getProductsLessThanPrice(PriceRequest request, StreamObserver<ProductResponse> responseObserver) {
        System.out.println("REACHABLE");
        List<Product> products = productRepository.findByPriceLessThan(request.getPrice());

        try{
            for(Product product: products){
                ProductResponse response= ProductResponse.newBuilder()
                        .setId(product.getId())
                        .setName(product.getName())
                        .setPrice(product.getPrice())
                        .build();
                responseObserver.onNext(response);
                TimeUnit.SECONDS.sleep(1);
            }
            responseObserver.onCompleted();

        }
        catch (Exception e){
            responseObserver.onError(e);
        }

    }


    // CLIENT STREAMING
    @Override
    public StreamObserver<OrderRequest> checkTotalOrderSummary(StreamObserver<TotalOrderSummary> responseObserver) {
        System.out.println("REACHABLE");
        return new StreamObserver<OrderRequest>() {
            private int totalQuantity = 0;
            private double totalPrice = 0.0;

            @Override
            public void onNext(OrderRequest orderRequest) {
                long id = orderRequest.getId();
                int qty = orderRequest.getQty();
                double price = 0.0;
                Optional<Product> product = productRepository.findById(id);
                if (product.isPresent()) {
                    price = product.get().getPrice();
                }
                totalQuantity += qty;
                totalPrice += (price * qty);

            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("error :" + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                TotalOrderSummary orderSummary = TotalOrderSummary.newBuilder().setTotalPrice(totalPrice)
                        .setTotalQuantity(totalQuantity).build();
                responseObserver.onNext(orderSummary);
                responseObserver.onCompleted();
            }
        };
    }

    // BIDIRECTIONAL STREAMING
    @Override
    public StreamObserver<ProductRequest> getAllProducts(StreamObserver<ProductResponse> responseObserver) {
        System.out.println("REACHABLE");
       return  new StreamObserver<ProductRequest>() {
           @Override
           public void onNext(ProductRequest productRequest) {
               long id=productRequest.getId();
               Product product=productRepository.findById(id).orElseThrow(()->new RuntimeException("Product Id not found"));
               ProductResponse productResponse= ProductResponse.newBuilder().setId(product.getId())
                       .setName(product.getName())
                       .setPrice(product.getPrice())
                       .build();
               responseObserver.onNext(productResponse);

           }

           @Override
           public void onError(Throwable throwable) {
                responseObserver.onError(throwable);
           }

           @Override
           public void onCompleted() {
               responseObserver.onCompleted();
           }
       };
    }
}
