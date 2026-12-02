
package com.example.demo.controller;

import com.example.demo.dto.TeamRequest;
import com.example.demo.entity.Team;
import com.example.demo.service.TeamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    // Create Team
    @PostMapping
    public Team createTeam(@RequestBody TeamRequest request) {
        return teamService.createTeam(request);
    }

    // Get All Teams
    @GetMapping
    public List<Team> getAllTeams() {
        return teamService.getAllTeams();
    }

    // Get Team By ID
    @GetMapping("/{id}")
    public Team getTeamById(@PathVariable Long id) {
        return teamService.getTeamById(id);
    }

    // Update Team
    @PutMapping("/{id}")
    public Team updateTeam(
            @PathVariable Long id,
            @RequestBody TeamRequest request) {
        return teamService.updateTeam(id, request);
    }

    // Delete Team
    @DeleteMapping("/{id}")
    public void deleteTeam(@PathVariable Long id) {
        teamService.deleteTeam(id);
    }

    // Add User To Team
    @PostMapping("/{teamId}/users/{userId}")
    public Team addUserToTeam(
            @PathVariable Long teamId,
            @PathVariable Long userId) {
        return teamService.addUserToTeam(teamId, userId);
    }

    // Remove User From Team
    @DeleteMapping("/{teamId}/users/{userId}")
    public Team removeUserFromTeam(
            @PathVariable Long teamId,
            @PathVariable Long userId) {
        return teamService.removeUserFromTeam(teamId, userId);
    }
}
