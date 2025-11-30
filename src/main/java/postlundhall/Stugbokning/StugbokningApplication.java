package postlundhall.Stugbokning;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StugbokningApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(StugbokningApplication.class, args);
	}

    public void run(String... args) throws Exception {
        System.out.println("--------------------------------------------------------");
        System.out.println("Stugbokning is now running!");
        System.out.println("Access Stugbokning at: http://localhost:8080/login");
        System.out.println("Or try API's via src/resources/api-tests in your IDE. From this file, click run-button on line 2, 7, 14, etc., to execute any request ");
        System.out.println("To shut down the application: close this terminal");
        System.out.println("--------------------------------------------------------");
    }

}
