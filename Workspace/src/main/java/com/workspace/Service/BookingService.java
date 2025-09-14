package com.workspace.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.workspace.Model.BookingStatus;
import com.workspace.Model.Slot;
import com.workspace.Model.Workspace;
import com.workspace.Repository.SlotRepository;
import com.workspace.Repository.WorkspaceRepository;
import com.workspace.dto.BookingDTO;

@Service
public class BookingService {

	@Autowired
	private SlotRepository slotRepo;

	@Autowired
	private WorkspaceRepository workspaceRepo;

	//book slots
	public boolean bookSlots(Long userId, Long workspaceId, LocalDate day, LocalTime startTime, int numberOfSlots) {
		Workspace ws = workspaceRepo.findById(workspaceId)
				.orElseThrow(() -> new RuntimeException("Workspace not found"));

		List<Slot> slots = slotRepo.findByWorkspaceAndDayAndStartTimeGreaterThanEqualOrderByStartTimeAsc(ws, day,
				startTime);

		if (slots.size() < numberOfSlots
				|| slots.stream().limit(numberOfSlots).anyMatch(s -> s.getStatus() != BookingStatus.AVAILABLE)) {
			return false;
		}

		slots.stream().limit(numberOfSlots).forEach(s -> s.book(userId));
		slotRepo.saveAll(slots.stream().limit(numberOfSlots).toList());
		return true;
	}

	//book multiple slots
	public boolean bookMultipleSlots(Long userId, Long workspaceId, List<Long> slotIds) {
		List<Slot> slots = slotRepo.findAllById(slotIds);

		if (slots.isEmpty())
			return false;

		for (Slot slot : slots) {
			if (!slot.getWorkspace().getId().equals(workspaceId) || slot.getStatus() != BookingStatus.AVAILABLE) {
				return false;
			}
		}
		slots.forEach(s -> s.book(userId));
		slotRepo.saveAll(slots);
		return true;
	}

	//cancel multiple slots
	public boolean cancelMultipleSlots(Long workspaceId, List<Long> slotIds) {
		List<Slot> slots = slotRepo.findAllById(slotIds);

		if (slots.isEmpty())
			return false;

		for (Slot slot : slots) {
			if (!slot.getWorkspace().getId().equals(workspaceId)) {
				return false;
			}
		}
		slots.forEach(Slot::cancel);
		slotRepo.saveAll(slots);
		return true;
	}

	//cancel slot using numberOfSlots and startTime
	public boolean cancelSlots(Long workspaceId, LocalDate day, LocalTime startTime, int numberOfSlots) {
		Workspace ws = workspaceRepo.findById(workspaceId)
				.orElseThrow(() -> new RuntimeException("Workspace not found"));
		List<Slot> slots = slotRepo.findByWorkspaceAndDayAndStartTimeGreaterThanEqualOrderByStartTimeAsc(ws, day,
				startTime);

		if (slots.size() < numberOfSlots)
			return false;

		slots.stream().limit(numberOfSlots).forEach(Slot::cancel);
		slotRepo.saveAll(slots.stream().limit(numberOfSlots).toList());
		return true;
	}

	//get slots by workspaceId
	public List<Slot> getSlotsByWorkspace(Long workspaceId) {
		Workspace ws = workspaceRepo.findById(workspaceId)
				.orElseThrow(() -> new RuntimeException("Workspace not found"));
		return slotRepo.findByWorkspace(ws);
	}

	//slot availability check
	public boolean checkSlotAvailability(Long workspaceId, LocalDate day, LocalTime startTime) {
		Workspace ws = workspaceRepo.findById(workspaceId)
				.orElseThrow(() -> new RuntimeException("Workspace not found"));
		return slotRepo.findByWorkspaceAndDayAndStartTime(ws, day, startTime)
				.map(slot -> slot.getStatus() == BookingStatus.AVAILABLE).orElse(false);
	}

	//get user bookings
	public List<BookingDTO> getBookingsByUser(Long userId) {
		List<Slot> bookedSlots = slotRepo.findByUserId(userId);
		return bookedSlots.stream().map(this::mapToBookingDTO).collect(Collectors.toList());
	}

	//get workspace bookings
	public List<BookingDTO> getBookingsByWorkspace(Long workspaceId) {
		Workspace ws = workspaceRepo.findById(workspaceId)
				.orElseThrow(() -> new RuntimeException("Workspace not found"));

		List<Slot> bookedSlots = slotRepo.findByWorkspaceAndStatus(ws, BookingStatus.CONFIRMED);
		return bookedSlots.stream().map(this::mapToBookingDTO).collect(Collectors.toList());
	}

	public boolean cancelSingleSlot(Long workspaceId, LocalDate day, LocalTime startTime) {
		Workspace ws = workspaceRepo.findById(workspaceId)
				.orElseThrow(() -> new RuntimeException("Workspace not found"));

		return slotRepo.findByWorkspaceAndDayAndStartTime(ws, day, startTime).map(slot -> {
			slot.cancel();
			slotRepo.save(slot);
			return true;
		}).orElse(false);
	}

	private BookingDTO mapToBookingDTO(Slot slot) {
		BookingDTO dto = new BookingDTO();
		dto.setBookedDate(slot.getDay());
		dto.setStartTime(slot.getStartTime());
		dto.setEndTime(slot.getStartTime().plusMinutes(slot.getDurationMinutes()));
		dto.setWorkspaceName(slot.getWorkspace().getName());
		dto.setWorkspaceLocation(slot.getWorkspace().getLocation());
		dto.setUserId(slot.getUserId());
		dto.setStatus(slot.getStatus());
		dto.setWorkspaceId(slot.getWorkspace().getId());
		return dto;
	}
}
