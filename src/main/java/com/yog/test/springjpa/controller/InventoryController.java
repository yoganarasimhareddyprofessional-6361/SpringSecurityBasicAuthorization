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
