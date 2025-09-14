package com.workspace.Model;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Slot {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private LocalDate day;
	private LocalTime startTime;
	private int durationMinutes = 30;

	@ManyToOne
	@JoinColumn(name = "workspace_id", nullable = false)
	@JsonIgnore
	private Workspace workspace;

	private Long userId;
	@Enumerated(EnumType.STRING)
	private BookingStatus status = BookingStatus.AVAILABLE;

	public Long getId() {
		return id;
	}

	public LocalDate getDay() {
		return day;
	}

	public void setDay(LocalDate day) {
		this.day = day;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public int getDurationMinutes() {
		return durationMinutes;
	}

	public void setDurationMinutes(int durationMinutes) {
		this.durationMinutes = durationMinutes;
	}

	public Workspace getWorkspace() {
		return workspace;
	}

	public void setWorkspace(Workspace workspace) {
		this.workspace = workspace;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public void setStatus(BookingStatus status) {
		this.status = status;
	}

	public boolean isAvailable() {
		return status == BookingStatus.AVAILABLE;
	}

	public void book(Long userId) {
		this.userId = userId;
		this.status = BookingStatus.CONFIRMED;
	}

	public void cancel() {
		this.userId = null;
		this.status = BookingStatus.AVAILABLE;
	}

	public LocalTime getEndTime() {
		return startTime.plusMinutes(durationMinutes);
	}
}
