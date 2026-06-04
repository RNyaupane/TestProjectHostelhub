package com.hostelhub.hostelhub.controllers;

import com.hostelhub.hostelhub.services.RoomService;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HomeController {

    private final RoomService roomService;

    public HomeController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/")
    public String home() {
        return "pages/home";
    }

    @GetMapping("/rooms")
    public String rooms(Model model) {

        model.addAttribute("rooms", roomService.getAllRooms());

        return "pages/rooms";
    }

    @GetMapping("/rooms/{id}")
    public String roomDetail(@PathVariable String id, Model model) {

        return "pages/room-detail";
    }

    @GetMapping("/facilities")
    public String facilities() {
        return "pages/facilities";
    }

    @GetMapping("/gallery")
    public String gallery() {
        return "pages/gallery";
    }

}