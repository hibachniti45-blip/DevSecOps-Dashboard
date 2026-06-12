package com.example.devsecops;

import com.example.devsecops.NexusResult;
import com.example.devsecops.NexusService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nexus")
@CrossOrigin("*")
public class NexusController {

    private final NexusService service;

    public NexusController(NexusService service) {
        this.service = service;
    }

    @PostMapping
    public NexusResult save(@RequestBody NexusResult result) {
        return service.save(result);
    }

    @GetMapping
    public List<NexusResult> getAll() {
        return service.getAll();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}