
package com.example.demo.service;

import com.example.demo.dto.ProjectRequest;
import com.example.demo.dto.ProjectResponse;
import com.example.demo.entity.Organization;
import com.example.demo.entity.Project;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.OrganizationRepository;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final NotificationService notificationService;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            NotificationService notificationService) {

        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.notificationService = notificationService;
    }

    public ProjectResponse createProject(ProjectRequest request) {
        Project project = new Project();
        updateProjectFields(project, request);

        return mapToResponse(projectRepository.save(project));
    }

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ProjectResponse getProjectById(Long id) {
        Project project = findProject(id);
        return mapToResponse(project);
    }

    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project project = findProject(id);
        updateProjectFields(project, request);

        return mapToResponse(projectRepository.save(project));
    }

    public void deleteProject(Long id) {
        Project project = findProject(id);
        projectRepository.delete(project);
    }

    public ProjectResponse addMember(Long projectId, Long userId) {
        Project project = findProject(projectId);
        User user = findUser(userId);

        boolean alreadyMember = project.getMembers()
                .stream()
                .anyMatch(member -> member.getId().equals(user.getId()));

        if (!alreadyMember) {
            project.getMembers().add(user);
            projectRepository.save(project);

            notificationService.createNotification(
                    user,
                    "You have been added to project: " + project.getName(),
                    "PROJECT_ADDED"
            );
        }

        return mapToResponse(project);
    }

    public ProjectResponse removeMember(Long projectId, Long userId) {
        Project project = findProject(projectId);
        User user = findUser(userId);

        project.getMembers().remove(user);

        return mapToResponse(projectRepository.save(project));
    }

    private void updateProjectFields(Project project, ProjectRequest request) {
        User owner = findUser(request.getOwnerId());

        Organization organization = organizationRepository
                .findById(request.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organization not found with id: "
                                + request.getOrganizationId()));

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setOrganization(organization);
        project.setStatus(request.getStatus());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id: " + id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + id));
    }

    private ProjectResponse mapToResponse(Project project) {
        ProjectResponse response = new ProjectResponse();

        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setOwnerId(project.getOwner().getId());
        response.setOwnerName(project.getOwner().getName());
        response.setOrganizationId(project.getOrganization().getId());
        response.setOrganizationName(project.getOrganization().getName());
        response.setStatus(project.getStatus());
        response.setStartDate(project.getStartDate());
        response.setEndDate(project.getEndDate());

        Set<Long> memberIds = project.getMembers()
                .stream()
                .map(User::getId)
                .collect(Collectors.toSet());

        response.setMemberIds(memberIds);

        return response;
    }
}
