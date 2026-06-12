package com.example.devsecops;

public class ProjectCreateDTO {

    private String name;
    private String description;
    private String visibility;

    private String priority;
    private String status;

    private String developers;
    private String managers;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDevelopers() { return developers; }
    public void setDevelopers(String developers) { this.developers = developers; }

    public String getManagers() { return managers; }
    public void setManagers(String managers) { this.managers = managers; }
}
