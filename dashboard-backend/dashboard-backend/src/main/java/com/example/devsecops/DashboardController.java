package com.example.devsecops; 
import org.springframework.security.access.prepost.PreAuthorize; 
import org.springframework.web.bind.annotation.GetMapping; 
import org.springframework.web.bind.annotation.RequestMapping; 
import org.springframework.web.bind.annotation.RestController; 

@RestController 
@RequestMapping("/dashboard") 
public class DashboardController { 

    @GetMapping("/dashboardAdmin") 
    @PreAuthorize("hasRole('ADMIN')") 
    public String hello() { 
        return "Dashboard ADMIN sécurisé"; 
    } 

    @GetMapping("/dashboardManager") 
    @PreAuthorize("hasRole('MANAGER')") 
    public String managerDashboard() { 
        return "Dashboard MANAGER sécurisé"; 
    } 

    @GetMapping("/dashboardDev") 
    @PreAuthorize("hasRole('DEVELOPER')") 
    public String devopsDashboard() { 
        return "Dashboard DEV sécurisé"; 
    } 
}