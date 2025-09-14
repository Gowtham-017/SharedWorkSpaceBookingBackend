package com.workspace.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.workspace.Model.Workspace;

public interface WorkspaceRepository extends JpaRepository<Workspace,Long> {

}
