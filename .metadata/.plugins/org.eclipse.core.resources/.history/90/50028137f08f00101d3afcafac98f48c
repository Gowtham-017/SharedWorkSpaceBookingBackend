package com.workspace.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.workspace.Model.BookingStatus;
import com.workspace.Model.Slot;
import com.workspace.Model.Workspace;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

    // Get all slots for a workspace
    List<Slot> findByWorkspace(Workspace workspace);

    // Get slots by workspace + day
    List<Slot> findByWorkspaceAndDay(Workspace workspace, LocalDate day);

    // Get a slot by workspace + day + startTime
    Optional<Slot> findByWorkspaceAndDayAndStartTime(Workspace workspace, LocalDate day, LocalTime startTime);

    // Get consecutive slots starting from a time
    List<Slot> findByWorkspaceAndDayAndStartTimeGreaterThanEqualOrderByStartTimeAsc(
            Workspace workspace, LocalDate day, LocalTime startTime);
    
    List<Slot> findByUserId(Long userId);
    List<Slot> findByWorkspaceAndStatus(Workspace workspace, BookingStatus confirmed);
}