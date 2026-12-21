package com.example.fish_care.zip.controller;

import com.example.fish_care.zip.model.Size;
import com.example.fish_care.zip.service.AquariumService;
import com.example.fish_care.zip.service.NotificationService;
import com.example.fish_care.zip.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;

// UI: pages of the aquarium owner
@Controller
@RequestMapping("/owner")
public class OwnerController {

    private final AquariumService aquariumService;
    private final UserService userService;
    private final NotificationService notificationService;

    public OwnerController(AquariumService aquariumService,
                           UserService userService,
                           NotificationService notificationService) {
        this.aquariumService = aquariumService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    //read: my aquariums
    @GetMapping
    public String showAquariums(HttpSession session, Model model) {
        int userId = (Integer) session.getAttribute("userId");
        model.addAttribute("aquariums", aquariumService.getAquariumsFor(userId));
        model.addAttribute("unreadCount", notificationService.unreadCount(userId));
        model.addAttribute("now", LocalDateTime.now());
        return "owner-aquariums";
    }

    //create aquarium
    @GetMapping("/aquariums/new")
    public String showCreateForm(Model model) {
        model.addAttribute("sizes", Size.values());
        return "owner-aquarium-new";
    }

    @PostMapping("/aquariums/save")
    public String createAquarium(@RequestParam("name") String name,
                                 @RequestParam("size") Size size,
                                 @RequestParam("salinity") double salinity,
                                 HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.createAquarium(userId, name, size, salinity);
        return "redirect:/owner";
    }

    //read: one aquarium
    @GetMapping("/aquariums/{id}")
    public String showAquarium(@PathVariable("id") int id, HttpSession session, Model model) {
        int userId = (Integer) session.getAttribute("userId");
        model.addAttribute("aquarium", aquariumService.getAquariumFor(userId, id));
        model.addAttribute("assignedAquarists", userService.getAquaristsOfAquarium(userId, id));
        model.addAttribute("allAquarists", userService.getAllAquarists());
        model.addAttribute("now", LocalDateTime.now());
        model.addAttribute("today", LocalDate.now());
        return "owner-aquarium";
    }

    //delete aquarium
    @PostMapping("/aquariums/{id}/delete")
    public String deleteAquarium(@PathVariable("id") int id, HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.deleteAquarium(userId, id);
        return "redirect:/owner";
    }

    //assign an aquarist
    @PostMapping("/aquariums/{id}/assign")
    public String assignAquarist(@PathVariable("id") int id,
                                 @RequestParam("aquaristId") int aquaristId,
                                 HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.assignAquarist(userId, id, aquaristId);
        return "redirect:/owner/aquariums/" + id;
    }

    //unassign an aquarist
    @PostMapping("/aquariums/{id}/unassign")
    public String unassignAquarist(@PathVariable("id") int id,
                                   @RequestParam("aquaristId") int aquaristId,
                                   HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.unassignAquarist(userId, id, aquaristId);
        return "redirect:/owner/aquariums/" + id;
    }

    //read: list of all aquarists
    @GetMapping("/aquarists")
    public String showAquarists(Model model) {
        model.addAttribute("aquarists", userService.getAllAquarists());
        return "owner-aquarists";
    }

    //notifications
    @GetMapping("/notifications")
    public String showNotifications(HttpSession session, Model model) {
        int userId = (Integer) session.getAttribute("userId");
        model.addAttribute("notifications", notificationService.getForOwner(userId));
        return "owner-notifications";
    }
    @PostMapping("/notifications/read/{id}")
    public String markRead(@PathVariable("id") int id, HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        notificationService.markRead(userId, id);
        return "redirect:/owner/notifications";
    }
    @PostMapping("/notifications/read-all")
    public String markAllRead(HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        notificationService.markAllRead(userId);
        return "redirect:/owner/notifications";
    }
}
