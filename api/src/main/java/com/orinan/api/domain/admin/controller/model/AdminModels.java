package com.orinan.api.domain.admin.controller.model;

import com.orinan.api.domain.user.controller.model.UserResponse;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.db.user.enums.UserRole;
import com.orinan.db.user.enums.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public final class AdminModels {

    private AdminModels() {
    }

    public record UpdateUser(@NotNull UserRole role, @NotNull UserStatus status) {
    }

    public record UserDetail(UserResponse user, long ownedWorkspaces) {
    }

    public record WorkspaceRow(WorkspaceResponse workspace, String ownerName, long memberCount) {
    }

    public record Settings(@NotNull Boolean showRecentActivity, @NotNull Integer pageSize) {
    }

    public record Answer(@NotBlank @Size(max = 2000) String answer) {
    }

    public record SignupDay(LocalDate day, long count) {
    }

    public record Dashboard(long users, long registeredUsers, long workspaces, long activeWorkspaces,
                            long pendingWorkspaces, long connections, long platforms, long tickets,
                            long openTickets, List<SignupDay> signups) {
    }
}
