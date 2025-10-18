package com.yog.test.springjpa.service;

import com.yog.test.springjpa.entity.Inventory;
import org.springframework.data.domain.Page;

import java.util.List;


public interface InventoryService {

    public Inventory addInventory(Inventory inventory);

    public Inventory updateInventory(int id, Inventory inventory);

    public String deleteInventoryById(int id);

    public Inventory getInventoryById(int id);

    public List<Inventory> getInventoryByName(String name);

    public List<Inventory> getInventoryByDescription(String description);

    public List<Inventory> getInventoryByNameAndDescription(String name, String description);

    public List<Inventory> getInventoryByNameOrDescription(String name, String description);

    public List<Inventory> getInventoryProductByPriceCustomQuery(Double price);

    public List<Inventory> getAllInventory();


}
