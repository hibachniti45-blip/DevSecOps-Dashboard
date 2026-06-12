package com.example.devsecops;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/alerts")
@CrossOrigin(origins = "http://localhost:4200")
public class AlertConfigController {

    private final AlertConfigRepository repo;

    public AlertConfigController(AlertConfigRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<AlertConfig> getAll() {
        return repo.findAll();
    }

    @PostMapping
    public AlertConfig create(@RequestBody AlertConfig config) {
        return repo.save(config);
    }

    @PutMapping("/{id}")
    public AlertConfig update(@PathVariable Long id,
                               @RequestBody AlertConfig config) {
        config.setId(id);
        return repo.save(config);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}