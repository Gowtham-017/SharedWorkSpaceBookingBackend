package com.workspace.Controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.workspace.Model.Slot;
import com.workspace.Model.Workspace;
import com.workspace.Service.BookingService;
import com.workspace.Service.WorkspaceService;
import com.workspace.dto.BookingDTO;

@RestController
@RequestMapping("/api/workspaces")
public class Controller {

    @Autowired
    private WorkspaceService workspaceService;

    @Autowired
    private BookingService bookingService;
    
                            //---------- Workspace ----------\\

    //post
    @PostMapping
    public ResponseEntity<Workspace> createWorkspace(@RequestBody Workspace workspace) {
        return ResponseEntity.ok(workspaceService.createWorkspace(workspace));
    }
    
    //getall
    @GetMapping
    public ResponseEntity<List<Workspace>> getAllWorkspaces() {
        return ResponseEntity.ok(workspaceService.getAllWorkspaces());
    }

    //get by ID
    @GetMapping("/{id}")
    public ResponseEntity<Workspace> getWorkspaceById(@PathVariable Long id) {
        return ResponseEntity.ok(workspaceService.getWorkspaceById(id));
    }

    //put
    @PutMapping("/{id}")
    public ResponseEntity<Workspace> updateWorkspace(@PathVariable Long id, @RequestBody Workspace workspace) {
        return ResponseEntity.ok(workspaceService.updateWorkspace(id, workspace));
    }

    //delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkspace(@PathVariable Long id) {
        workspaceService.deleteWorkspace(id);
        return ResponseEntity.noContent().build();
    }

    							//---------- Slot ----------\\

    //get slots by workspaceId
    @GetMapping("/{workspaceId}/slots")
    public ResponseEntity<List<Slot>> getSlots(@PathVariable Long workspaceId) {
        return ResponseEntity.ok(bookingService.getSlotsByWorkspace(workspaceId));
    }

    //check slots by workspaceId
    @GetMapping("/{workspaceId}/slots/check")
    public ResponseEntity<Boolean> checkSlotAvailability(
            @PathVariable Long workspaceId,
            @RequestParam LocalDate day,
            @RequestParam LocalTime startTime) {

        return ResponseEntity.ok(bookingService.checkSlotAvailability(workspaceId, day, startTime));
    }
    
    
    						//---------- Booking Slots ----------\\

    //book single slot
    @PostMapping("/{workspaceId}/book")
    public ResponseEntity<String> bookSlots(
            @PathVariable Long workspaceId,
            @RequestParam Long userId,
            @RequestParam LocalDate day,
            @RequestParam LocalTime startTime,
            @RequestParam int numberOfSlots) {

        boolean success = bookingService.bookSlots(userId, workspaceId, day, startTime, numberOfSlots);
        return success ? ResponseEntity.ok("Booking successful") 
                       : ResponseEntity.badRequest().body("Slots not available");
    }
    
  //book multiple slots
    @PostMapping("/{workspaceId}/book-multiple")
    public ResponseEntity<String> bookMultipleSlots(
            @PathVariable Long workspaceId,
            @RequestParam Long userId,
            @RequestBody List<Long> slotIds) {

        boolean success = bookingService.bookMultipleSlots(userId, workspaceId, slotIds);
        return success ? ResponseEntity.ok("Multiple slots booked successfully")
                       : ResponseEntity.badRequest().body("Unable to book requested slots");
    }

    						//---------- Cancel Slots ----------\\
    
    //cancel slots
    @PostMapping("/{workspaceId}/cancel")
    public ResponseEntity<String> cancelSlots(
            @PathVariable Long workspaceId,
            @RequestParam LocalDate day,
            @RequestParam LocalTime startTime,
            @RequestParam int numberOfSlots) {

        boolean success = bookingService.cancelSlots(workspaceId, day, startTime, numberOfSlots);
        return success ? ResponseEntity.ok("Booking cancelled") 
                       : ResponseEntity.badRequest().body("Unable to cancel booking");
    }
    
    //cancel single slots of workspaceId
    @PostMapping("/{workspaceId}/cancelSingleslot")
    public ResponseEntity<String> cancelSingleSlot(
            @PathVariable Long workspaceId,
            @RequestParam LocalDate day,
            @RequestParam LocalTime startTime) {

        boolean success = bookingService.cancelSingleSlot(workspaceId, day, startTime);
        return success ? ResponseEntity.ok("Slot cancelled")
                       : ResponseEntity.badRequest().body("Unable to cancel slot");
    }

    //cancel multiple slots
    @PostMapping("/{workspaceId}/cancel-multiple")
    public ResponseEntity<String> cancelMultipleSlots(
            @PathVariable Long workspaceId,
            @RequestBody List<Long> slotIds) {

        boolean success = bookingService.cancelMultipleSlots(workspaceId, slotIds);
        return success ? ResponseEntity.ok("Multiple slots cancelled successfully")
                       : ResponseEntity.badRequest().body("Unable to cancel requested slots");
    }
    
    					//---------- View Bookings ----------\\
    
    //get bookings of a user
    @GetMapping("/bookings/user/{userId}")
    public ResponseEntity<List<BookingDTO>> getBookingsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getBookingsByUser(userId));
    }

    //get bookings of a workspace
    @GetMapping("/bookings/workspace/{workspaceId}")
    public ResponseEntity<List<BookingDTO>> getBookingsByWorkspace(@PathVariable Long workspaceId) {
        return ResponseEntity.ok(bookingService.getBookingsByWorkspace(workspaceId));
    }
}