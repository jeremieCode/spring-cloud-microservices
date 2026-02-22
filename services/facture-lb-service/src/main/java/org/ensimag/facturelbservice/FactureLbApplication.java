package org.ensimag.facturelbservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class FactureLbApplication {
    public static void main(String[] args) {
        SpringApplication.run(FactureLbApplication.class, args);
    }
}
