

package com.rest.sts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.rest.sts", "com.shopkart"})
@EnableJpaRepositories(basePackages = "com.shopkart.repository")
@EntityScan(basePackages = "com.shopkart.entity")
public class ShopKart1Application 
{

    public static void main(String[] args)
    {
        SpringApplication.run(ShopKart1Application.class, args);
    }
}
