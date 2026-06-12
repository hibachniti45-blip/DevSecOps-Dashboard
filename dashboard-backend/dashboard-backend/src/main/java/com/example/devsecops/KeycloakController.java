package com.example.devsecops;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class KeycloakController {

    private final KeycloakService keycloakService;

    public KeycloakController(KeycloakService keycloakService) {
        this.keycloakService = keycloakService;
    }

    @GetMapping("/developers")
    public List<KeycloakService.UserDTO> getDevelopers() {
        return keycloakService.getUsersByRole("DEVELOPER");   // ← adapte le nom exact du rôle
    }

    @GetMapping("/managers")
    public List<KeycloakService.UserDTO> getManagers() {
        return keycloakService.getUsersByRole("MANAGER");     // ← adapte le nom exact du rôle
    }

    @GetMapping("/project-users")
    public ProjectUsersResponse getProjectUsers() {
        return new ProjectUsersResponse(
                keycloakService.getUsersByRole("DEVELOPER"),
                keycloakService.getUsersByRole("MANAGER")
        );
    }

    public static class ProjectUsersResponse {
        public List<KeycloakService.UserDTO> developers;
        public List<KeycloakService.UserDTO> managers;

        public ProjectUsersResponse(List<KeycloakService.UserDTO> developers, 
                                    List<KeycloakService.UserDTO> managers) {
            this.developers = developers;
            this.managers = managers;
        }
    }
}