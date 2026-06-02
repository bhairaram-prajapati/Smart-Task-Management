package com.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ====================================================
 * SmartTaskManagerApplication - Entry Point
 * ====================================================
 *
 * This is the starting point of the entire Spring Boot application.
 * When you run this class, Spring Boot:
 * 1. Scans all classes in 'com.taskmanager' package
 * 2. Creates a Spring IoC container (ApplicationContext)
 * 3. Auto-configures all components (database, security, etc.)
 * 4. Starts an embedded Tomcat web server on port 8080
 *
 * ====================================================
 * @SpringBootApplication = Three annotations in one:
 * ====================================================
 *
 * 1. @Configuration
 *    - Marks this class as a source of Spring bean definitions
 *    - Any @Bean methods here would be detected
 *
 * 2. @EnableAutoConfiguration
 *    - Tells Spring Boot to automatically configure your app
 *    - Sees MySQL driver on classpath? Auto-configures DataSource
 *    - Sees Spring Security? Auto-configures security
 *    - Sees JPA? Auto-configures EntityManager
 *
 * 3. @ComponentScan
 *    - Scans this package AND all sub-packages
 *    - Finds @Component, @Service, @Repository, @Controller etc.
 *    - Registers them as Spring beans (managed objects)
 *
 * ====================================================
 * HOW TO RUN:
 * ====================================================
 * Option 1: mvn spring-boot:run
 * Option 2: Right-click main() → Run in your IDE
 * Option 3: mvn package, then java -jar target/smart-task-manager-1.0.0.jar
 */
@SpringBootApplication
public class SmartTaskManagerApplication {

    public static void main(String[] args) {
        /*
         * SpringApplication.run() does all the heavy lifting:
         * - Creates ApplicationContext
         * - Registers all beans
         * - Starts embedded server
         * - Connects to database
         * - Applies security configuration
         */
        SpringApplication.run(SmartTaskManagerApplication.class, args);
    }
}
