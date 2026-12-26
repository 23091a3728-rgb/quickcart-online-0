# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY backend/pom.xml .
COPY backend/src ./src

RUN sed -i 's#</dependencies>#<dependency><groupId>com.h2database</groupId><artifactId>h2</artifactId><scope>runtime</scope></dependency></dependencies>#' pom.xml

COPY <<'EOF' src/main/resources/application-demo.properties
spring.datasource.url=jdbc:h2:mem:quickcart;MODE=MySQL;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create
EOF

COPY <<'EOF' src/main/java/com/quickcart/config/DemoData.java
package com.quickcart.config;

import com.quickcart.enums.ProductShape;
import com.quickcart.service.*;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;

@Configuration
@Profile("demo")
public class DemoData {
    @Bean
    CommandLineRunner seed(AccountService accounts, ShopService shops, ProductService products) {
        return args -> {
            var owner = accounts.registerOwner("Demo Owner", "9000000002", "Demo@1234");
            var shop = shops.register(owner.getId(), "Demo Mart", "Demo Street", 17.385, 78.4867);
            products.add(owner.getId(), shop.getId(), "Rice 1kg", "Grocery",
                    new BigDecimal("80"), 500, null, null, ProductShape.BAG);
            products.add(owner.getId(), shop.getId(), "Sunflower Oil 1L", "Grocery",
                    new BigDecimal("150"), 500, null, null, ProductShape.BOTTLE);
            accounts.addEmployee(owner.getId(), shop.getId(), "Demo Staff", "9000000003", "Demo@1234");
            accounts.registerCustomer("Demo Customer", "9000000001", "Demo@1234");
        };
    }
}
EOF

RUN mvn -q -B clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70"
ENV SPRING_PROFILES_ACTIVE=demo
CMD ["java", "-jar", "app.jar"]
