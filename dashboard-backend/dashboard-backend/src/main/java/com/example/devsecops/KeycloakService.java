package com.example.devsecops;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class KeycloakService {

    private final Keycloak keycloak;

    public KeycloakService(Keycloak keycloak) {
        this.keycloak = keycloak;
    }

    public List<UserDTO> getUsersByRole(String roleName) {
        try {
            RealmResource realm = keycloak.realm("devsecops-dashboard");

            List<UserRepresentation> users = realm.roles()
                    .get(roleName)
                    .getUserMembers(0, 5000);

            System.out.println("✅ Rôle '" + roleName + "' → " + users.size() + " utilisateur(s)");

            return users.stream()
                    .map(u -> new UserDTO(
                            u.getId(),
                            u.getUsername(),
                            u.getFirstName() != null ? u.getFirstName() : "",
                            u.getLastName() != null ? u.getLastName() : "",
                            u.getEmail() != null ? u.getEmail() : ""
                    ))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("❌ Erreur getUsersByRole(" + roleName + "): " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    public List<String> getAllRoles() {
        try {
            RealmResource realm = keycloak.realm("devsecops-dashboard");
            return realm.roles().list().stream()
                    .map(RoleRepresentation::getName)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
    
    
    
    public List<String> getUsernamesByRole(String roleName) {
        return getUsersByRole(roleName).stream()
                .map(user -> user.username)
                .collect(Collectors.toList());
    }
    
    

    public static class UserDTO {
        public String id;
        public String username;
        public String firstName;
        public String lastName;
        public String email;

        public UserDTO(String id, String username, String firstName, String lastName, String email) {
            this.id = id;
            this.username = username;
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
        }
    }
}