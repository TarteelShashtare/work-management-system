
package com.example.demo.controller;

import com.example.demo.dto.TeamRequest;
import com.example.demo.entity.Team;
import com.example.demo.service.TeamService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    // ADMIN and MANAGER can create teams
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Team createTeam(@RequestBody TeamRequest request) {
        return teamService.createTeam(request);
    }

    // All roles can view teams
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER', 'VIEWER')")
    public List<Team> getAllTeams() {
        return teamService.getAllTeams();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER', 'VIEWER')")
    public Team getTeamById(@PathVariable Long id) {
        return teamService.getTeamById(id);
    }

    // ADMIN and MANAGER can update teams
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Team updateTeam(
            @PathVariable Long id,
            @RequestBody TeamRequest request) {
        return teamService.updateTeam(id, request);
    }

    // ADMIN and MANAGER can delete teams
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteTeam(@PathVariable Long id) {
        teamService.deleteTeam(id);
    }

    // ADMIN and MANAGER can add users to teams
    @PostMapping("/{teamId}/users/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Team addUserToTeam(
            @PathVariable Long teamId,
            @PathVariable Long userId) {
        return teamService.addUserToTeam(teamId, userId);
    }

    // ADMIN and MANAGER can remove users from teams
    @DeleteMapping("/{teamId}/users/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Team removeUserFromTeam(
            @PathVariable Long teamId,
            @PathVariable Long userId) {
        return teamService.removeUserFromTeam(teamId, userId);
    }
}

