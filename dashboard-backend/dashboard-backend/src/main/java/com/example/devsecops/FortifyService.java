package com.example.devsecops;

import com.example.devsecops.FortifyResult;
import com.example.devsecops.FortifyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FortifyService {

    private final FortifyRepository repository;

    public FortifyService(FortifyRepository repository) {
        this.repository = repository;
    }

    public FortifyResult save(FortifyResult result) {
        return repository.save(result);
    }

    public List<FortifyResult> getAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}