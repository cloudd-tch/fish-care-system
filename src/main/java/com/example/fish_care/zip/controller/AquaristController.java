package com.example.fish_care.zip.controller;

import com.example.fish_care.zip.service.AquariumService;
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

@Controller
@RequestMapping("/aquarist")
public class AquaristController {

    private final AquariumService aquariumService;

    public AquaristController(AquariumService aquariumService) {
        this.aquariumService = aquariumService;
    }

    //read
    @GetMapping
    public String showAquariums(HttpSession session, Model model) {
        int userId = (Integer) session.getAttribute("userId");
        model.addAttribute("aquariums", aquariumService.getAquariumsFor(userId));
        model.addAttribute("now", LocalDateTime.now());
        return "aquarist-aquariums";
    }
    @GetMapping("/aquariums/{id}")
    public String showAquarium(@PathVariable("id") int id, HttpSession session, Model model) {
        int userId = (Integer) session.getAttribute("userId");
        model.addAttribute("aquarium", aquariumService.getAquariumFor(userId, id));
        model.addAttribute("now", LocalDateTime.now());
        model.addAttribute("today", LocalDate.now());
        return "aquarist-aquarium";
    }

    //creating notifications
    @PostMapping("/aquariums/{id}/feed")
    public String feed(@PathVariable("id") int id, HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.feed(userId, id);
        return "redirect:/aquarist/aquariums/" + id;
    }
    @PostMapping("/aquariums/{id}/clean")
    public String clean(@PathVariable("id") int id, HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.clean(userId, id);
        return "redirect:/aquarist/aquariums/" + id;
    }
    @PostMapping("/aquariums/{id}/change-water")
    public String changeWater(@PathVariable("id") int id,
                              @RequestParam("salinity") double salinity,
                              HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.changeWater(userId, id, salinity);
        return "redirect:/aquarist/aquariums/" + id;
    }
    @PostMapping("/aquariums/{id}/check-spawn")
    public String checkSpawn(@PathVariable("id") int id, HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        aquariumService.markSpawnChecked(userId, id);
        return "redirect:/aquarist/aquariums/" + id;
    }
}
