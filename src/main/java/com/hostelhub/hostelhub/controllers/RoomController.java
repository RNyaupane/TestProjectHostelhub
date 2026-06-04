package com.hostelhub.hostelhub.controllers;

import com.hostelhub.hostelhub.entities.Room;
import com.hostelhub.hostelhub.enums.RoomStatus;
import com.hostelhub.hostelhub.enums.RoomType;
import com.hostelhub.hostelhub.repositories.RoomRepository;
import com.hostelhub.hostelhub.services.RoomService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Controller
public class RoomController {

    private final RoomService roomService;
    private final RoomRepository roomRepository;

    public RoomController(RoomService roomService, RoomRepository roomRepository) {
        this.roomService = roomService;
        this.roomRepository = roomRepository;
    }

    // Dashboard
    @GetMapping({"admin/", "admin/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("content", "components/admin/dashboard");
        return "layout/admin-layout";
    }

    // Room List
    @GetMapping("/admin/rooms")
    public String roomList(Model model) {
        model.addAttribute("rooms", roomService.getAllRooms());
        model.addAttribute("content", "components/admin/room-list");
        return "layout/admin-layout";
    }

    // Add Room Form
    @GetMapping("/admin/rooms/add")
    public String addRoomForm(Model model) {
        model.addAttribute("room", new Room());
        model.addAttribute("types", RoomType.values());
        model.addAttribute("statuses", RoomStatus.values());
        model.addAttribute("formAction", "/admin/rooms/save");
        model.addAttribute("formTitle", "Add Room");
        model.addAttribute("content", "components/admin/add-room");
        return "layout/admin-layout";
    }

    // Save Room
    @PostMapping("/admin/rooms/save")
    public String saveRoom(@Valid @ModelAttribute Room room,
                           BindingResult bindingResult,
                           @RequestParam("roomImages") MultipartFile[] roomImages,
                           @RequestParam(value = "existingImages", required = false) List<String> existingImages,
                           Model model,
                           RedirectAttributes redirectAttributes) throws IOException {

        //Handling Image First
        List<String> imageNames = new ArrayList<>();
        String uploadDir = "src/main/resources/static/uploads/";
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) uploadFolder.mkdirs();

        for (MultipartFile image : roomImages) {
            if (!image.isEmpty()) {
                String fileName = image.getOriginalFilename();
                Path filePath = Paths.get(uploadDir).resolve(fileName);
                Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                imageNames.add(fileName);
            }
        }

        // Manually validate images
        if (imageNames.isEmpty()) {
            bindingResult.rejectValue("images", "required", "At least one image is required");
        }

        room.setImages(imageNames);

        //Check for duplicate room number
        if (roomRepository.existsByRoomNumber(room.getRoomNumber())) {
            bindingResult.rejectValue("roomNumber", "duplicate", "Room number already exists");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("types", RoomType.values());
            model.addAttribute("statuses", RoomStatus.values());
            model.addAttribute("formAction", "/admin/rooms/save");
            model.addAttribute("formTitle", "Add Room");
            model.addAttribute("content", "components/admin/add-room");
            return "layout/admin-layout";
        }


        roomService.saveRoom(room);
        redirectAttributes.addFlashAttribute("success", "Room added successfully");
        return "redirect:/admin/rooms";
    }

    // Edit Room Form
    @GetMapping("/admin/rooms/edit/{id}")
    public String editRoomForm(@PathVariable Long id, Model model) {
        model.addAttribute("room", roomService.getRoomById(id));
        model.addAttribute("types", RoomType.values());
        model.addAttribute("statuses", RoomStatus.values());
        model.addAttribute("formAction", "/admin/rooms/update");
        model.addAttribute("formTitle", "Edit Room");
        model.addAttribute("content", "components/admin/add-room");
        return "layout/admin-layout";
    }

    // Update Room
    @PostMapping("/admin/rooms/update")
    public String updateRoom(@Valid @ModelAttribute Room room,
                             BindingResult bindingResult,
                             @RequestParam("roomImages") MultipartFile[] roomImages,
                             @RequestParam(value = "existingImages", required = false) List<String> existingImages,
                             Model model,
                             RedirectAttributes redirectAttributes) throws IOException {

        System.out.println("Existing images received: " + existingImages);

        //Handling images first
        List<String> imageNames = new ArrayList<>();
        if (existingImages != null) imageNames.addAll(existingImages);

        String uploadDir = "src/main/resources/static/uploads/";
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) uploadFolder.mkdirs();

        for (MultipartFile image : roomImages) {
            if (!image.isEmpty()) {
                String fileName = image.getOriginalFilename();
                Path filePath = Paths.get(uploadDir).resolve(fileName);
                Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                imageNames.add(fileName);
            }
        }

        // Manually validate images (only if no existing and no new)
        if (imageNames.isEmpty()) {
            bindingResult.rejectValue("images", "required", "At least one image is required");
        }

        room.setImages(imageNames);

        //Check for duplicate Room Number
        if (roomRepository.existsByRoomNumberAndIdNot(room.getRoomNumber(), room.getId())) {
            bindingResult.rejectValue("roomNumber", "duplicate", "Room number already exists");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("types", RoomType.values());
            model.addAttribute("statuses", RoomStatus.values());
            model.addAttribute("formAction", "/admin/rooms/update");
            model.addAttribute("formTitle", "Edit Room");
            model.addAttribute("content", "components/admin/add-room");
            return "layout/admin-layout";
        }


        roomService.saveRoom(room);
        redirectAttributes.addFlashAttribute("success", "Room updated successfully");
        return "redirect:/admin/rooms";
    }


    // Delete Room
    @GetMapping("/admin/rooms/delete/{id}")
    public String deleteRoom(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        String message = roomService.deleteRoom(id);

        redirectAttributes.addFlashAttribute("success", message);

        return "redirect:/admin/rooms";
    }
}