# 2) Basic Auth (Authorization)

- Reuse existing project —> spring JPA with inventory management

- Step 1: ENTITY:

```java
package com.yog.test.springjpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
//@Entity(name = "inventory_tbl")
@Entity
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private Double price;
    //@Column(name = "product_desc")
    private String description;
    //@Column(name = "productType")
    private String productType;

}

```

- Step 2: REPOSITORY

```java
package com.yog.test.springjpa.repository;

import com.yog.test.springjpa.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

//JpaRepository<Inventory,Integer> --> JpaRepository<Entity Class , Data type of primary key>
//@Repository -- is optional As Spring recognizes the repositories by the fact that they extend one of the predefined Repository interfaces.
public interface InventoryRepository extends JpaRepository<Inventory, Integer> {

    //JPA queries ( findBy + attribute name )
    List<Inventory> findByName(String name);

    //JPA queries ( findBy + attribute name )
    List<Inventory> findByDescription(String description);

    //JPA queries ( findBy + attribute name 1 + operator + attribute name 2 )
    List<Inventory> findByNameAndDescription(String name, String description);

    //JPA queries ( findBy + attribute name 1 + operator + attribute name 2 )
    List<Inventory> findByNameOrDescription(String name, String description);

    //@Query(value = "SELECT * FROM inventory_tbl WHERE price = ?1",nativeQuery = true)
    @Query("from Inventory i where i.price= ?1 ")
    // use always entity class name when ur using position based parameter
    //position based parameter
    //@Query("from inventory_tbl p where p.price= :price") //named parameter base index
    List<Inventory> findByInventoryPrice(Double price);

}

```

- Step 3: Service layer

```java
package com.yog.test.springjpa.repository;

import com.yog.test.springjpa.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

//JpaRepository<Inventory,Integer> --> JpaRepository<Entity Class , Data type of primary key>
//@Repository -- is optional As Spring recognizes the repositories by the fact that they extend one of the predefined Repository interfaces.
public interface InventoryRepository extends JpaRepository<Inventory, Integer> {

    //JPA queries ( findBy + attribute name )
    List<Inventory> findByName(String name);

    //JPA queries ( findBy + attribute name )
    List<Inventory> findByDescription(String description);

    //JPA queries ( findBy + attribute name 1 + operator + attribute name 2 )
    List<Inventory> findByNameAndDescription(String name, String description);

    //JPA queries ( findBy + attribute name 1 + operator + attribute name 2 )
    List<Inventory> findByNameOrDescription(String name, String description);

    //@Query(value = "SELECT * FROM inventory_tbl WHERE price = ?1",nativeQuery = true)
    @Query("from Inventory i where i.price= ?1 ")
    // use always entity class name when ur using position based parameter
    //position based parameter
    //@Query("from inventory_tbl p where p.price= :price") //named parameter base index
    List<Inventory> findByInventoryPrice(Double price);

}

```

- Step 4: Service Implementation layer

```java
package com.yog.test.springjpa.service;

import com.yog.test.springjpa.entity.Inventory;
import com.yog.test.springjpa.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

//Am not any validations in any of the methods cz am only using this example for JPA/JPA queries
@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryRepository repo;

    @Override
    public Inventory addInventory(Inventory inventory) {
        return repo.save(inventory);
    }

    @Override
    public Inventory updateInventory(int id, Inventory inventory) {
        //        for update
        Optional<Inventory> byId = repo.findById(id);
        //        1st :get repo by id
        //2nd : if repo has data then update by using save operation
        if (byId.isPresent()) {
            Inventory inventory1 = byId.get();
            inventory1.setName(inventory.getName());
            inventory1.setDescription(inventory.getDescription());
            inventory1.setPrice(inventory.getPrice());
            return repo.save(inventory1);
        }
        return null;
    }

    @Override
    public String deleteInventoryById(int id) {
        repo.deleteById(id);
        return "Inventory deleted";
    }

    @Override
    public Inventory getInventoryById(int id) {
        Optional<Inventory> byId = repo.findById(id);
        return byId.orElse(null);
    }

    @Override
    public List<Inventory> getInventoryByName(String name) {
        return repo.findByName(name);
    }

    @Override
    public List<Inventory> getInventoryByDescription(String description) {
        return repo.findByDescription(description);
    }

    @Override
    public List<Inventory> getInventoryByNameAndDescription(String name, String description) {
        return repo.findByNameAndDescription(name, description);
    }

    @Override
    public List<Inventory> getInventoryByNameOrDescription(String name, String description) {
        return repo.findByNameOrDescription(name, description);
    }

    @Override
    public List<Inventory> getInventoryProductByPriceCustomQuery(Double price) {
        return repo.findByInventoryPrice(price);
    }

    @Override
    public List<Inventory> getAllInventory() {
        return repo.findAll();
    }

}

```

- Step 5 : Config Layer
    - Remember to annotate `@EnableGlobalMethodSecurity(prePostEnabled = true)` for role based auth and also `csrf(csrf -> csrf.disable())` or else post and put wont work.

```java
package com.yog.test.springjpa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class EMSUpdatedSecurityConfig {

    //Step 1: Add @EnableWebSecurity to enable Spring Security
    //Step 2: Add @Configuration to enable Spring Security Configuration
    //Step 3: Add user details service bean
    //Step 4: Add password encoder bean
    //Step 5: use bean of passwords encoder in userDetailsService method for password encoding
    //Step 6: create a securityFilterChain of http security and use it in configure method for security configuration
    //VERIFY --> /inventory/home wont have security exceptthis all child endpoints of  /inventory will have security

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails STAFF = User.withUsername("yog").password(passwordEncoder.encode("Meow@1")).roles("STAFF").build();
        UserDetails PRODUCT_OWNER = User.withUsername("Dis").password(passwordEncoder.encode("Meow@2")).roles("PRODUCT_MANAGER").build();
        UserDetails CONSUMER = User.withUsername("Dur").password(passwordEncoder.encode("Meow@3")).roles("CONSUMER").build();
        return new InMemoryUserDetailsManager(STAFF, PRODUCT_OWNER, CONSUMER);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                // 1. Use authorizeHttpRequests() instead of authorizeRequests()
                .authorizeHttpRequests(authorize -> authorize
                        // 2. Use requestMatchers() instead of antMatchers()
                        // Combine all authorization rules into a single block
                        .requestMatchers("/inventory/home").permitAll()
                        .requestMatchers("/inventory/**").authenticated() //except /home all are secured
                        .anyRequest().denyAll() // Good practice: deny anything not explicitly permitted or authenticated
                )
                // 3. Use Lambda DSL or withDefaults() for httpBasic
                .httpBasic(withDefaults()) // or .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

```

- Step 6: Controller Layer
  Note : use `@PreAuthorize` with ROLE_ as prefix to define authorization on role level as below
    - `//PRODUCT_MANAGER --> add, update, delete inventory and all other get requests to search inventory`
    - `//STAFF --> Has access to search inventory requests and to update inventory.`
    - `//CONSUMER --> only has access to search inventory requests no access to add,update or delete.`

```java
package com.yog.test.springjpa.controller;

import com.yog.test.springjpa.entity.Inventory;
import com.yog.test.springjpa.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    //PRODUCT_MANAGER --> add, update, delete inventory and all other get requests to search inventory
    //STAFF --> Has access to search inventory requests and to update inventory.
    //CONSUMER --> only has access to search inventory requests no access to add,update or delete.

    @Autowired
    private InventoryService service;

    @GetMapping("/home")
    //DO NOT SECURE -- ALL CAN ACCESS
    public String showHome() {
        return "Home Page";
    }

    @GetMapping("/{id}")
    //SECURE -- ALL CONSUMER, PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF') OR hasAuthority('ROLE_CONSUMER')")
    public Inventory getInventoryById(@PathVariable int id) {
        return service.getInventoryById(id);
    }

    @GetMapping("/all")
    //SECURE -- ALL CONSUMER, PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF') OR hasAuthority('ROLE_CONSUMER')")
    public List<Inventory> getAllInventory() {
        return service.getAllInventory();
    }

    @GetMapping("/name/{name}")
    //SECURE -- ALL CONSUMER, PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF') OR hasAuthority('ROLE_CONSUMER')")
    public List<Inventory> getInventoryByName(@PathVariable String name) {
        return service.getInventoryByName(name);
    }

    @GetMapping("/description/{description}")
    //SECURE -- ALL CONSUMER, PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF') OR hasAuthority('ROLE_CONSUMER')")
    public List<Inventory> getInventoryByDescription(@PathVariable String description) {
        return service.getInventoryByDescription(description);
    }

    @GetMapping("/name/{name}/and/description/{description}")
    //SECURE -- ALL CONSUMER, PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF') OR hasAuthority('ROLE_CONSUMER')")
    public List<Inventory> getInventoryByNameAndDescription(@PathVariable String name, @PathVariable String description) {
        return service.getInventoryByNameAndDescription(name, description);
    }

    @GetMapping("/name/{name}/or/description/{description}")
    //SECURE -- ALL CONSUMER, PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF') OR hasAuthority('ROLE_CONSUMER')")
    public List<Inventory> getInventoryByNameOrDescription(@PathVariable String name, @PathVariable String description) {
        return service.getInventoryByNameOrDescription(name, description);
    }

    @GetMapping("/price/{price}")
    //SECURE -- ALL CONSUMER, PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF') OR hasAuthority('ROLE_CONSUMER')")
    public List<Inventory> getInventoryProductByPriceCustomQuery(@PathVariable Double price) {
        return service.getInventoryProductByPriceCustomQuery(price);
    }

    @DeleteMapping("/delete/{id}")
    //SECURE -- ONLY PRODUCT_MANAGER
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER')")
    public String deleteInventoryById(@PathVariable int id) {
        return service.deleteInventoryById(id);
    }

    @PostMapping("/add")
    //SECURE -- ONLY PRODUCT_MANAGER
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER')")
    public Inventory addInventory(@RequestBody Inventory inventory) {
        return service.addInventory(inventory);
    }

    @PutMapping("/update/{id}")
    //SECURE -- BOTH PRODUCT_MANAGER , STAFF
    @PreAuthorize("hasAuthority('ROLE_PRODUCT_MANAGER') OR hasAuthority('ROLE_STAFF')")
    public Inventory updateInventory(@PathVariable int id, @RequestBody Inventory inventory) {
        return service.updateInventory(id, inventory);
    }

}

```

- Step 7: application.properties:

```java
spring.application.name=springJpa

# Server Config
server.port=9986

        # Database Config
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/springjpa
spring.datasource.username=root
spring.datasource.password=Meow@123456

        #DDL-auto
spring.jpa.hibernate.ddl-auto=update
# you can have create(creates schema and tables fr you),update (updates if any changes on schema or table configured),none

# ORM Config --> which converts ur method into a Query based on ur DB Drivers.
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# to see queries on console
spring.jpa.show-sql=true
        #format sql
spring.jpa.properties.hibernate.format_sql=true

        # Note : if you are using camelCasing in ur entity then it will add "_" by default while creation of schema to overcome this we can add below prop
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
# example if my entity has private String productDescription without above prop in schema it will create product_description as column by default
# if u add above prop then it will create column as defined on entity
# other workaround is using @Column on entity class on top of ur parameter.

        #after spring 2.5 version you have to tel spring to load this file
#spring.sql.init.mode=embedded
#ALWAYS,Always initialize the database.
        #EMBEDDED, Only initialize an embedded database.
#NEVER Never initialize the database.
        spring.jpa.defer-datasource-initialization=true

```