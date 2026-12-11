package pl.inz.zamowieniabackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ZamowieniaBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZamowieniaBackendApplication.class, args);
    }

}
