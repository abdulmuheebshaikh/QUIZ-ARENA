
package com.quizarena.controller;

import com.quizarena.dto.CreateRoomRequest;
import com.quizarena.dto.JoinRoomRequest;
import com.quizarena.dto.RoomLobbyView;
import com.quizarena.dto.RoomSummaryView;
import com.quizarena.entity.Room;
import com.quizarena.service.RoomService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // CREATE ROOM PAGE
    @GetMapping("/create")
    public String createRoomPage(Model model) {
        model.addAttribute("createRoomRequest", new CreateRoomRequest());
        return "rooms/create";
    }

    // CREATE ROOM
    @PostMapping("/create")
    public String createRoom(
            @Valid @ModelAttribute CreateRoomRequest request,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "rooms/create";
        }

        try {
            Room room = roomService.createRoom(
                    authentication.getName(),
                    request.getMaxPlayers()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Room created successfully!"
            );

            return "redirect:/rooms/" + room.getRoomCode();

        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "rooms/create";
        }
    }

    // JOIN ROOM PAGE
    @GetMapping("/join")
    public String joinRoomPage(Model model) {
        model.addAttribute("joinRoomRequest", new JoinRoomRequest());
        return "rooms/join";
    }

    // JOIN ROOM
    @PostMapping("/join")
    public String joinRoom(
            @Valid @ModelAttribute JoinRoomRequest request,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "rooms/join";
        }

        try {
            Room room = roomService.joinRoom(
                    authentication.getName(),
                    request.getRoomCode()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage", "You joined the room successfully!"
            );

            return "redirect:/rooms/" + room.getRoomCode();

        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "rooms/join";
        }
    }

    // ROOM LOBBY
    @GetMapping("/{roomCode}")
    public String roomLobby(
            @PathVariable String roomCode,
            Authentication authentication,
            Model model) {

        RoomLobbyView lobby = roomService.getLobbyView(
                authentication.getName(), roomCode
        );

        model.addAttribute("lobby", lobby);

        return "rooms/lobby";
    }

    // LEAVE ROOM
    @PostMapping("/{roomCode}/leave")
    public String leaveRoom(
            @PathVariable String roomCode,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            roomService.leaveRoom(
                    authentication.getName(), roomCode
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage", "You left the room."
            );

            return "redirect:/dashboard";

        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage()
            );

            return "redirect:/rooms/" + roomCode;
        }
    }

    // START QUIZ
    @PostMapping("/{roomCode}/start")
    public String startRoom(
            @PathVariable String roomCode,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            roomService.startRoom(
                    authentication.getName(), roomCode
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Quiz room started!"
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage()
            );
        }

        return "redirect:/rooms/" + roomCode;
    }

    // MY ROOMS
    @GetMapping("/my-rooms")
    public String myRooms(
            Authentication authentication,
            Model model) {

        List<RoomSummaryView> rooms =
                roomService.getActiveRoomsForUser(
                        authentication.getName()
                );

        model.addAttribute("rooms", rooms);

        return "rooms/my-rooms";
    }
}
