package com.example.devsecops;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final GitLabService gitLabService;

    public ProjectService(ProjectRepository projectRepository, GitLabService gitLabService) {
        this.projectRepository = projectRepository;
        this.gitLabService = gitLabService;
    }
    
    
    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé avec id: " + id));
    }
    
    

    @Transactional
    public Project addProject(Project project) {
        Long gitlabId = gitLabService.createProject(
                project.getName(),
                project.getDescription(),
                project.getVisibility()
        );
        System.out.println("GITLAB ID = " + gitlabId);

        project.setGitlabProjectId(gitlabId);
        return projectRepository.save(project);
    }

    @Transactional	
    public Project updateProject(Long id, Project projectDetails) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé avec id: " + id));

        gitLabService.updateProject(
                project.getGitlabProjectId(),
                projectDetails.getName(),
                projectDetails.getDescription()
        );

        project.setName(projectDetails.getName());
        project.setDescription(projectDetails.getDescription());
        project.setPriority(projectDetails.getPriority());
        project.setStatus(projectDetails.getStatus());
        project.setDevelopers(projectDetails.getDevelopers());
        project.setManagers(projectDetails.getManagers());
        project.setTools(projectDetails.getTools());

        return projectRepository.save(project);
    }

    @Transactional
    public Project updateProjectList(Long gitlabId, Project projectData) {

        System.out.println("UPDATE PROJECT gitlabId = " + gitlabId);

        Project project = projectRepository.findByGitlabProjectId(gitlabId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé avec gitlabId: " + gitlabId));

        project.setPriority(projectData.getPriority());
        project.setStatus(projectData.getStatus());
        project.setDevelopers(projectData.getDevelopers());
        project.setManagers(projectData.getManagers());
        project.setTools(projectData.getTools());

        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProjectByGitlabId(Long gitlabId) {

        gitLabService.deleteProject(gitlabId);

        projectRepository.findByGitlabProjectId(gitlabId)
                .ifPresent(projectRepository::delete);
    }

    @Transactional
    public Project saveProjectRoles(Project projectData) {

        Project project = projectRepository.findByGitlabProjectId(projectData.getGitlabProjectId())
                .orElse(new Project());

        project.setGitlabProjectId(projectData.getGitlabProjectId());
        project.setName(projectData.getName());
        project.setDescription(projectData.getDescription());
        project.setPriority(projectData.getPriority());
        project.setStatus(projectData.getStatus());
        project.setDevelopers(projectData.getDevelopers());
        project.setManagers(projectData.getManagers());
        project.setTools(projectData.getTools());

        return projectRepository.save(project);
    }

    @Transactional
    public Project removeProjectRoles(Long gitlabId) {

        Project project = projectRepository.findByGitlabProjectId(gitlabId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé"));

        project.setDevelopers("");
        project.setManagers("");
        project.setPriority(null);
        project.setStatus(null);
        project.setTools("");

        return projectRepository.save(project);
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }
    

    
    @Transactional
    public Project reassignDeveloper(Long gitlabId, String newDevelopers) {
        Optional<Project> optionalProject = projectRepository.findByGitlabProjectId(gitlabId);
        
        if (optionalProject.isEmpty()) {
            optionalProject = projectRepository.findById(gitlabId);
        }

        Project project = optionalProject
                .orElseThrow(() -> new RuntimeException("Projet non trouvé avec ID/GitLabID: " + gitlabId));

        project.setDevelopers(newDevelopers);

        System.out.println("✅ Manager a réassigné le développeur → Projet ID " 
                           + project.getId() + " (GitLab: " + project.getGitlabProjectId() 
                           + ") | Nouveau dev : " + newDevelopers);

        return projectRepository.save(project);
    }
    
    
    
    
    @Transactional
    public Project updateTools(Long gitlabId, List<String> tools) {

        Project project = projectRepository.findByGitlabProjectId(gitlabId)
                .or(() -> projectRepository.findById(gitlabId)) 
                .orElseThrow(() -> new RuntimeException("Projet introuvable: " + gitlabId));

        project.setTools(String.join(",", tools));

        return projectRepository.save(project);
    }



    


}
