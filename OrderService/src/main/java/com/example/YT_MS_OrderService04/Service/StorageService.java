package com.example.YT_MS_OrderService04.Service;


import com.example.YT_MS_OrderService04.Config.MinIOProperties;
import com.example.YT_MS_OrderService04.Dto.OrderResponseDto;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service

public class StorageService {

    @Autowired
    private  Configuration configuration;

    @Autowired
    private MinIOProperties minIOProperties;

    @Autowired
    private MinioClient minioClient;

    public OrderResponseDto saveInvoice(OrderResponseDto orderResponseDto){
        ByteArrayOutputStream pdf = convertToPdf(orderResponseDto);

        try {

            String objectKey="invoice-"+orderResponseDto.getOrderId()+".pdf";

            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(minIOProperties.getBucket())
                    .build());
            if(!exists){
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(minIOProperties.getBucket())
                        .build());
            }

            minioClient.putObject(PutObjectArgs.builder()
                            .bucket(minIOProperties.getBucket())
                            .object(objectKey)
                            .stream(
                                    new ByteArrayInputStream(pdf.toByteArray()),
                                    pdf.size(),
                                    -1
                            )
                            .contentType("application/pdf")
                            .build());

            System.out.println("Invoice saved to minio server");

            String url=generateDownloadUrl(objectKey);
            orderResponseDto.setUrl(url);
            return orderResponseDto;



        } catch (Exception e){
            throw new RuntimeException("Error Occurred while saving invoice to minio server: ",e);
        }

    }

    private ByteArrayOutputStream convertToPdf(OrderResponseDto orderResponseDto) {
        Map<String,Object> model=new HashMap<>();

        model.put("orderId",orderResponseDto.getOrderId());
        model.put("productId",orderResponseDto.getProductId());
        model.put("productName",orderResponseDto.getProductName());
        model.put("productPrice",orderResponseDto.getProductPrice());
        model.put("quantity",orderResponseDto.getQuantity());
        model.put("total",orderResponseDto.getTotalPrice());

        try {
            Template template = configuration.getTemplate("invoice.ftl");
            StringWriter htmlContent=new StringWriter();
            template.process(model,htmlContent);
            String html = htmlContent.toString();

            // CONVERSION TO PDF

            ByteArrayOutputStream byteArrayOutputStream=new ByteArrayOutputStream();
            PdfRendererBuilder builder=new PdfRendererBuilder();
            builder.withHtmlContent(html,null);
            builder.toStream(byteArrayOutputStream);
            builder.run();

            return byteArrayOutputStream;

        } catch (IOException e) {
            throw new RuntimeException("Error Occurred while creating template: ",e);
        } catch (TemplateException e) {
            throw new RuntimeException(e);
        }
    }


    public String generateDownloadUrl(String objectKey) {
        try{
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(minIOProperties.getBucket())
                            .method(Method.GET)
                            .object(objectKey)
                            .expiry(10, TimeUnit.MINUTES)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate URL",e);
        }
    }
}
