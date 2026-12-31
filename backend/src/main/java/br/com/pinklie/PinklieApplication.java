package br.com.pinklie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PinklieApplication {

    public static void main(String[] args) {
        SpringApplication.run(PinklieApplication.class, args);
    }
}
