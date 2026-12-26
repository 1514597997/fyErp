package fy.erp.masterdata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = "fy.erp")
@EnableDiscoveryClient
public class Application {

    static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
