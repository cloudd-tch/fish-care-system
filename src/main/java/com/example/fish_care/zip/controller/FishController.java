package com.example.fish_care.zip.controller;

import com.example.fish_care.zip.model.Fish;
import com.example.fish_care.zip.model.Sex;
import com.example.fish_care.zip.model.Species;
import com.example.fish_care.zip.service.AquariumService;
import com.example.fish_care.zip.service.FishService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/fish")
public class FishController {

    private final FishService fishService;
    private final AquariumService aquariumService;

    public FishController(FishService fishService, AquariumService aquariumService) {
        this.fishService = fishService;
        this.aquariumService = aquariumService;
    }

    //create
    @GetMapping("/new")
    public String showAddForm(@RequestParam("aquariumId") int aquariumId,
                              HttpSession session, Model model) {
        int userId = (Integer) session.getAttribute("userId");
        model.addAttribute("aquarium", aquariumService.getAquariumFor(userId, aquariumId));
        model.addAttribute("fish", new Fish());
        model.addAttribute("speciesList", Species.values());
        model.addAttribute("sexList", Sex.values());
        return "add-fish";
    }
    @PostMapping("/save")
    public String addFish(@RequestParam("aquariumId") int aquariumId,
                          @ModelAttribute("fish") Fish fish,
                          HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        fishService.addFish(userId, aquariumId, fish);
        return backToAquarium(session, aquariumId);
    }

    //update
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") int id, HttpSession session, Model model) {
        int userId = (Integer) session.getAttribute("userId");
        model.addAttribute("fish", fishService.getFish(userId, id));
        return "edit-fish";
    }
    @PostMapping("/update/{id}")
    public String updateFish(@PathVariable("id") int id,
                             @RequestParam("name") String name,
                             @RequestParam("color") String color,
                             @RequestParam("age") double age,
                             @RequestParam("length") double length,
                             @RequestParam("weight") double weight,
                             HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        Fish fish = fishService.updateFish(userId, id, name, color, age, length, weight);
        return backToAquarium(session, fish.getAquariumId());
    }

    //delete
    @PostMapping("/delete/{id}")
    public String deleteFish(@PathVariable("id") int id, HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        Fish fish = fishService.getFish(userId, id);
        fishService.removeFish(userId, id);
        return backToAquarium(session, fish.getAquariumId());
    }

    // after the action
    private String backToAquarium(HttpSession session, int aquariumId) {
        String role = (String) session.getAttribute("role");
        if("OWNER".equals(role))
            return "redirect:/owner/aquariums/" + aquariumId;
        return "redirect:/aquarist/aquariums/" + aquariumId;
    }
}
