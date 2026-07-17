package com.example.YT_MS_OrderService04.Config;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ConfigurationProperties(prefix = "minio")
public class MinIOProperties {

    private String url;
    private String accessKey;
    private String secretKey;
    private String bucket;

}
