package mywebsite.demo.controller;

import mywebsite.demo.model.Drone;
import mywebsite.demo.model.FlightLog;
import mywebsite.demo.model.User;
import mywebsite.demo.repository.DroneRepository;
import mywebsite.demo.repository.FlightLogRepository;
import mywebsite.demo.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final FlightLogRepository flightLogRepository;
    private final UserRepository userRepository;
    private final DroneRepository droneRepository;

    public HomeController(FlightLogRepository flightLogRepository,
                          UserRepository userRepository,
                          DroneRepository droneRepository) {
        this.flightLogRepository = flightLogRepository;
        this.userRepository = userRepository;
        this.droneRepository = droneRepository;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model, Principal principal) {
        List<FlightLog> logs = flightLogRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        model.addAttribute("logs", logs);

        List<String> usedDroneModels = logs.stream()
                .map(FlightLog::getDrone)
                .filter(Objects::nonNull)
                .map(Drone::getModelName)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        model.addAttribute("usedDroneModels", usedDroneModels);

        if (principal != null) {
            User currentUser = userRepository.findByUsername(principal.getName()).orElse(null);
            model.addAttribute("currentUser", currentUser);

            if (currentUser != null) {
                List<Drone> myDrones = droneRepository.findByOwner(currentUser);
                model.addAttribute("myDrones", myDrones);

                Map<Long, Long> flightCounts = new HashMap<>();
                for (Drone d : myDrones) {
                    long count = logs.stream()
                            .filter(l -> l.getDrone() != null && l.getDrone().getId().equals(d.getId()))
                            .count();
                    flightCounts.put(d.getId(), count);
                }
                model.addAttribute("flightCounts", flightCounts);

                Set<Long> favoriteLogIds = currentUser.getFavoriteLogs().stream()
                        .map(FlightLog::getId)
                        .collect(Collectors.toSet());
                model.addAttribute("favoriteLogIds", favoriteLogIds);

                Set<Long> likedLogIds = logs.stream()
                        .filter(l -> l.getLikedByUsers() != null &&
                                l.getLikedByUsers().stream().anyMatch(u -> u.getId().equals(currentUser.getId())))
                        .map(FlightLog::getId)
                        .collect(Collectors.toSet());
                model.addAttribute("likedLogIds", likedLogIds);
            } else {
                model.addAttribute("myDrones", Collections.emptyList());
                model.addAttribute("flightCounts", Collections.emptyMap());
                model.addAttribute("favoriteLogIds", Collections.emptySet());
                model.addAttribute("likedLogIds", Collections.emptySet());
            }
        } else {
            model.addAttribute("currentUser", null);
            model.addAttribute("myDrones", Collections.emptyList());
            model.addAttribute("flightCounts", Collections.emptyMap());
            model.addAttribute("favoriteLogIds", Collections.emptySet());
            model.addAttribute("likedLogIds", Collections.emptySet());
        }

        return "index";
    }
}