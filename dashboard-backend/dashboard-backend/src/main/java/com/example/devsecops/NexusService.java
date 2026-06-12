package com.example.devsecops;

import com.example.devsecops.NexusResult;
import com.example.devsecops.NexusRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NexusService {

    private final NexusRepository repository;

    public NexusService(NexusRepository repository) {
        this.repository = repository;
    }

    public NexusResult save(NexusResult result) {
        return repository.save(result);
    }

    public List<NexusResult> getAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}