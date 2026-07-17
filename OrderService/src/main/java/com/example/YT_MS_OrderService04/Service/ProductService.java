package com.example.YT_MS_OrderService04.Service;


import com.example.*;
import com.example.YT_MS_OrderService04.Dto.PriceProductDto;
import com.example.YT_MS_OrderService04.Dto.TotalOrderSummaryDTO;
import com.example.YT_MS_OrderService04.Dto.OrderRequestDTO;
import com.example.YT_MS_OrderService04.Repository.OrderRepostitory;
import io.grpc.stub.StreamObserver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ProductService {

    @Autowired
    private OrderRepostitory orderRepostitory;

    @Autowired
    private ProductServiceGrpc.ProductServiceBlockingStub productServiceBlockingStub;

    @Autowired
    private  ProductServiceGrpc.ProductServiceStub productServiceStub;

//    UNARY
    public ProductResponse getProduct(long id){
        ProductRequest productRequest= ProductRequest.newBuilder().setId(id).build();
        return productServiceBlockingStub.getProductById(productRequest);
    }

    //    SERVER STREAMING
    public Flux<PriceProductDto> getProductsLessThanPrice(double price) {
        PriceRequest priceRequest = PriceRequest.newBuilder().setPrice(price).build();

        return Flux.<ProductResponse>create(sink -> {
            productServiceStub.getProductsLessThanPrice(priceRequest, new StreamObserver<ProductResponse>() {
                @Override
                public void onNext(ProductResponse productResponse) {
                    sink.next(productResponse);
                }

                @Override
                public void onError(Throwable throwable) {
                    sink.error(throwable);
                }

                @Override
                public void onCompleted() {
                    sink.complete();
                }
            });
        }).map(PriceProductDto::from);
    }


    // CLIENT STREAMING
    public TotalOrderSummaryDTO getTotalOrderSummary(List<OrderRequestDTO> orders) throws InterruptedException {
        AtomicReference<TotalOrderSummaryDTO> summaryHolder = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        StreamObserver<TotalOrderSummary> responseObserver=new StreamObserver<TotalOrderSummary>() {
            @Override
            public void onNext(TotalOrderSummary totalOrderSummary) {
                summaryHolder.set(new TotalOrderSummaryDTO(
                        totalOrderSummary.getTotalPrice(),
                        totalOrderSummary.getTotalQuantity()));
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("Error: "+ throwable.getMessage());
                latch.countDown();
            }

            @Override
            public void onCompleted() {
                System.out.println("Summary Received");
                latch.countDown();
            }
        };

        StreamObserver<OrderRequest> requestObserver=productServiceStub.checkTotalOrderSummary(responseObserver);

        try{
            for(OrderRequestDTO request:orders){
                OrderRequest orderRequest = OrderRequest.newBuilder().setId(request.id())
                        .setQty(request.qty()).build();
                requestObserver.onNext(orderRequest);
            }
            requestObserver.onCompleted();
        }
        catch (Exception e){
            requestObserver.onError(e);
        }

        latch.await();
        TotalOrderSummaryDTO result = summaryHolder.get();
        if (result == null) {
            throw new RuntimeException("No summary received from ProductService");
        }
        return result;

    }

    // BIDIRECTIONAL STREAMING

    public Flux<PriceProductDto> getAllProducts(List<OrderRequestDTO> orders) {

        return Flux.<ProductResponse>create(sink->{
            StreamObserver<ProductRequest> requestObserver=productServiceStub.getAllProducts(new StreamObserver<ProductResponse>() {
                @Override
                public void onNext(ProductResponse productResponse) {
                    sink.next(productResponse);
                }

                @Override
                public void onError(Throwable throwable) {
                    sink.error(throwable);
                }

                @Override
                public void onCompleted() {
                    sink.complete();
                }
            });

            try{
                for(OrderRequestDTO request:orders){
                    ProductRequest productRequest=ProductRequest.newBuilder().setId(request.id()).build();
                    requestObserver.onNext(productRequest);
                }
                requestObserver.onCompleted();
            }
            catch (Exception e){
                requestObserver.onError(e);
            }
        }).map(PriceProductDto::from);

    }
}
