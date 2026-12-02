
package com.example.demo.service;
import com.example.demo.dto.TeamRequest;
import com.example.demo.entity.Organization;
import com.example.demo.entity.Team;
import com.example.demo.entity.User;
import com.example.demo.repository.OrganizationRepository;
import com.example.demo.repository.TeamRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;

    public TeamService(
            TeamRepository teamRepository,
            OrganizationRepository organizationRepository,
            UserRepository userRepository) {

        this.teamRepository = teamRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
    }

    // Create Team
    public Team createTeam(TeamRequest request) {

        Organization organization = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        Team team = new Team();
        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team.setOrganization(organization);

        return teamRepository.save(team);
    }

    // Get All Teams
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    // Get Team By ID
    public Team getTeamById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
    }

    // Update Team
    public Team updateTeam(Long id, TeamRequest request) {

        Team team = getTeamById(id);

        Organization organization = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team.setOrganization(organization);

        return teamRepository.save(team);
    }

    // Delete Team
    public void deleteTeam(Long id) {
        Team team = getTeamById(id);
        teamRepository.delete(team);
    }

    // Add User To Team
    @Transactional
    public Team addUserToTeam(Long teamId, Long userId) {

        Team team = getTeamById(teamId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getOrganization() == null ||
                !user.getOrganization().getId().equals(team.getOrganization().getId())) {
            throw new RuntimeException("User and Team must belong to the same organization");
        }

        team.getUsers().add(user);

        return teamRepository.save(team);
    }

    // Remove User From Team
    @Transactional
    public Team removeUserFromTeam(Long teamId, Long userId) {

        Team team = getTeamById(teamId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        team.getUsers().remove(user);

        return teamRepository.save(team);
    }
}
