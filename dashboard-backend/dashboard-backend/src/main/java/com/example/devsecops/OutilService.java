package com.example.devsecops;

import com.example.devsecops.Outil;
import com.example.devsecops.OutilRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OutilService {

    @Autowired
    private OutilRepository repo;

    public List<Outil> getAll() {
        return repo.findAll();
    }

    public Outil save(Outil o) {
        o.setStatus("PENDING");
        o.setLastCheck(LocalDateTime.now());
        return repo.save(o);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public Outil update(Long id, Outil newOutil) {
        Outil o = repo.findById(id).orElseThrow();
        o.setName(newOutil.getName());
        o.setUrl(newOutil.getUrl());
        o.setToken(newOutil.getToken());
        return repo.save(o);
    }

    public Outil getById(Long id) {
        return repo.findById(id).orElseThrow();
    }

    // 🔥 Test connexion
    public String testTool(Outil outil) {

        try {
            WebClient client = WebClient.builder()
                    .baseUrl(outil.getUrl())
                    .build();

            client.get()
                    .headers(headers -> {
                        if (outil.getToken() != null && !outil.getToken().isEmpty()) {
                            headers.setBearerAuth(outil.getToken());
                        }
                    })
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            outil.setStatus("CONNECTED");

        } catch (Exception e) {
            outil.setStatus("ERROR");
        }

        outil.setLastCheck(LocalDateTime.now());
        repo.save(outil);

        return outil.getStatus();
    }

}
