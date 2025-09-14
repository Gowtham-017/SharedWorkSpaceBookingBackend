package com.workspace.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.workspace.Model.Slot;
import com.workspace.Model.Workspace;
import com.workspace.Repository.SlotRepository;
import com.workspace.Repository.WorkspaceRepository;

@Service
public class WorkspaceService {

	@Autowired
	private WorkspaceRepository workspaceRepo;

	@Autowired
	private SlotRepository slotRepo;

	// post
	public Workspace createWorkspace(Workspace workspace) {
		Workspace saved = workspaceRepo.save(workspace);
		generateSlots(saved, 30);
		return saved;
	}

	private void generateSlots(Workspace workspace, int slotMinutes) {
		LocalTime open = workspace.getOpenTime();
		LocalTime close = workspace.getCloseTime();

		LocalDate today = LocalDate.now();

		for (int i = 0; i < 15; i++) {
			LocalDate day = today.plusDays(i);
			LocalTime currentTime = open;

			while (currentTime.isBefore(close)) {
				Slot slot = new Slot();
				slot.setWorkspace(workspace);
				slot.setDay(day);
				slot.setStartTime(currentTime);
				slot.setDurationMinutes(slotMinutes);

				slotRepo.save(slot);
				currentTime = currentTime.plusMinutes(slotMinutes);
			}
		}
	}

	// get all
	public List<Workspace> getAllWorkspaces() {
		return workspaceRepo.findAll();
	}

	// get by ID
	public Workspace getWorkspaceById(Long id) {
		return workspaceRepo.findById(id).orElseThrow(() -> new RuntimeException("Workspace not found"));
	}

	// put
	public Workspace updateWorkspace(Long id, Workspace workspace) {
		Workspace existing = workspaceRepo.findById(id).orElseThrow(() -> new RuntimeException("Workspace not found"));

		existing.setName(workspace.getName());
		existing.setType(workspace.getType());
		existing.setCapacity(workspace.getCapacity());
		existing.setLocation(workspace.getLocation());
		existing.setOpenTime(workspace.getOpenTime());
		existing.setCloseTime(workspace.getCloseTime());

		return workspaceRepo.save(existing);
	}

	// delete
	public void deleteWorkspace(Long id) {
		workspaceRepo.findById(id).ifPresentOrElse(workspaceRepo::delete, () -> {
			throw new RuntimeException("Workspace not found");
		});
	}
}
