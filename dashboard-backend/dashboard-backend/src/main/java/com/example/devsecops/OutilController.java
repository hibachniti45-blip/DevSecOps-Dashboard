package com.example.devsecops;

import com.example.devsecops.Outil;
import com.example.devsecops.OutilService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outils")
@CrossOrigin(origins = "http://localhost:4200")
public class OutilController {

    @Autowired
    private OutilService service;

    @GetMapping
    public List<Outil> getAll() {
        return service.getAll();
    }

    @PostMapping
    public Outil create(@RequestBody Outil o) {
        return service.save(o);
    }

    @PutMapping("/{id}")
    public Outil update(@PathVariable Long id, @RequestBody Outil o) {
        return service.update(id, o);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/test/{id}")
    public Map<String, String> test(@PathVariable Long id) {

        Outil o = service.getById(id);

        String status = service.testTool(o);

        return Map.of(
                "status", status
        );
    }

}
