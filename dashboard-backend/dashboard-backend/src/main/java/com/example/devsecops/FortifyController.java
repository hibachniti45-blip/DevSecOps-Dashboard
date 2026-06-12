package com.example.devsecops;

import com.example.devsecops.FortifyResult;
import com.example.devsecops.FortifyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fortify")
@CrossOrigin("*")
public class FortifyController {

    private final FortifyService service;

    public FortifyController(FortifyService service) {
        this.service = service;
    }

    @PostMapping
    public FortifyResult save(@RequestBody FortifyResult result) {
        return service.save(result);
    }

    @GetMapping
    public List<FortifyResult> getAll() {
        return service.getAll();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}