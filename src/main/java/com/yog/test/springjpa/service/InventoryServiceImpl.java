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
