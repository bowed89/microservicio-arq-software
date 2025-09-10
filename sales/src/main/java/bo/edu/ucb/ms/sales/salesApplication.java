package bo.edu.ucb.ms.sales;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;


@SpringBootApplication
@EnableFeignClients
public class salesApplication {

	public static void main(String[] args) {
		SpringApplication.run(salesApplication.class, args);
	}

}
