package ma.emi.smartfile;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication @EnableScheduling
public class SmartFileApplication {
  public static void main(String[] args) { SpringApplication.run(SmartFileApplication.class, args); }
}
