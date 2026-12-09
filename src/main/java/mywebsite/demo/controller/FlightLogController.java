package mywebsite.demo.controller;

import mywebsite.demo.model.Drone;
import mywebsite.demo.model.FlightLog;
import mywebsite.demo.model.LogComment;
import mywebsite.demo.model.User;
import mywebsite.demo.repository.DroneRepository;
import mywebsite.demo.repository.FlightLogRepository;
import mywebsite.demo.repository.LogCommentRepository;
import mywebsite.demo.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class FlightLogController {

    private final FlightLogRepository flightLogRepository;
    private final UserRepository userRepository;
    private final DroneRepository droneRepository;
    private final LogCommentRepository logCommentRepository;

    public FlightLogController(FlightLogRepository flightLogRepository,
                               UserRepository userRepository,
                               DroneRepository droneRepository,
                               LogCommentRepository logCommentRepository) {
        this.flightLogRepository = flightLogRepository;
        this.userRepository = userRepository;
        this.droneRepository = droneRepository;
        this.logCommentRepository = logCommentRepository;
    }

    @PostMapping("/drones/add")
    public String addDrone(@RequestParam String modelName,
                           @RequestParam Double maxWindSpeed,
                           Principal principal) {
        if (principal == null) return "redirect:/login";
        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        Drone drone = new Drone();
        drone.setModelName(modelName);
        drone.setMaxWindSpeed(maxWindSpeed);
        drone.setOwner(currentUser);
        droneRepository.save(drone);
        return "redirect:/";
    }

    @PostMapping("/drones/delete/{id}")
    public String deleteDrone(@PathVariable Long id, Principal principal) {
        if (principal == null) return "redirect:/login";
        Drone drone = droneRepository.findById(id).orElse(null);
        if (drone != null && drone.getOwner().getUsername().equals(principal.getName())) {
            List<FlightLog> relatedLogs = flightLogRepository.findAll().stream()
                    .filter(l -> l.getDrone() != null && l.getDrone().getId().equals(id))
                    .toList();
            for (FlightLog l : relatedLogs) {
                l.setDrone(null);
            }
            flightLogRepository.saveAll(relatedLogs);
            droneRepository.delete(drone);
        }
        return "redirect:/";
    }

    @PostMapping("/api/logs/favorite/{id}")
    @ResponseBody
    @SuppressWarnings({"rawtypes", "unchecked"})
    public Map toggleFavoriteAjax(@PathVariable Long id, Principal principal) {
        Map result = new HashMap();
        if (principal == null) {
            result.put("error", "UNAUTHORIZED");
            return result;
        }

        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        FlightLog log = flightLogRepository.findById(id).orElse(null);
        if (log == null) {
            result.put("error", "NOT_FOUND");
            return result;
        }

        boolean alreadyFavorited = currentUser.getFavoriteLogs().stream()
                .anyMatch(fav -> fav.getId().equals(id));
        boolean nowFavorited;
        if (alreadyFavorited) {
            currentUser.getFavoriteLogs().removeIf(fav -> fav.getId().equals(id));
            nowFavorited = false;
        } else {
            currentUser.getFavoriteLogs().add(log);
            nowFavorited = true;
        }
        userRepository.save(currentUser);

        result.put("favorited", nowFavorited);
        result.put("totalFavorites", currentUser.getFavoriteLogs().size());
        return result;
    }

    @PostMapping("/api/logs/like/{id}")
    @ResponseBody
    @SuppressWarnings({"rawtypes", "unchecked"})
    public Map toggleLikeAjax(@PathVariable Long id, Principal principal) {
        Map result = new HashMap();
        if (principal == null) {
            result.put("error", "UNAUTHORIZED");
            return result;
        }

        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        FlightLog log = flightLogRepository.findById(id).orElse(null);
        if (log == null) {
            result.put("error", "NOT_FOUND");
            return result;
        }

        boolean alreadyLiked = log.getLikedByUsers().stream()
                .anyMatch(u -> u.getId().equals(currentUser.getId()));
        boolean nowLiked;
        if (alreadyLiked) {
            log.getLikedByUsers().removeIf(u -> u.getId().equals(currentUser.getId()));
            nowLiked = false;
        } else {
            log.getLikedByUsers().add(currentUser);
            nowLiked = true;
        }
        flightLogRepository.save(log);

        result.put("liked", nowLiked);
        result.put("likeCount", log.getLikedByUsers().size());
        return result;
    }

    @PostMapping("/logs/{id}/comment")
    public String addComment(@PathVariable Long id,
                             @RequestParam String content,
                             Principal principal) {
        if (principal == null) return "redirect:/login";

        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        FlightLog log = flightLogRepository.findById(id).orElse(null);

        if (log != null && content != null && !content.trim().isEmpty()) {
            LogComment comment = new LogComment();
            comment.setContent(content.trim());
            comment.setCreatedAt(LocalDateTime.now());
            comment.setAuthor(currentUser);
            comment.setFlightLog(log);
            logCommentRepository.save(comment);
        }
        return "redirect:/";
    }

    @PostMapping("/comments/delete/{id}")
    public String deleteComment(@PathVariable Long id, Principal principal) {
        if (principal == null) return "redirect:/login";

        LogComment comment = logCommentRepository.findById(id).orElse(null);
        if (comment != null && comment.getAuthor() != null &&
                comment.getAuthor().getUsername().equals(principal.getName())) {
            logCommentRepository.delete(comment);
        }
        return "redirect:/";
    }

    @PostMapping("/logs/create")
    public String createLog(@RequestParam String locationName,
                            @RequestParam String description,
                            @RequestParam(required = false) Double latitude,
                            @RequestParam(required = false) Double longitude,
                            @RequestParam(required = false) Long droneId,
                            @RequestParam("mediaFile") MultipartFile mediaFile,
                            Principal principal) throws IOException {
        if (principal == null) return "redirect:/login";

        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        FlightLog log = new FlightLog();
        log.setLocationName(locationName);
        log.setDescription(description);
        log.setLatitude(latitude);
        log.setLongitude(longitude);
        log.setCreatedAt(LocalDateTime.now());
        log.setAuthor(currentUser);

        if (droneId != null) {
            droneRepository.findById(droneId).ifPresent(log::setDrone);
        }

        if (mediaFile != null && !mediaFile.isEmpty()) {
            saveMediaFile(mediaFile, log);
        }

        flightLogRepository.save(log);
        return "redirect:/";
    }

    @GetMapping("/logs/edit/{id}")
    public String editLogPage(@PathVariable Long id, Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        FlightLog log = flightLogRepository.findById(id).orElse(null);
        if (log == null || log.getAuthor() == null || !log.getAuthor().getUsername().equals(principal.getName())) {
            return "redirect:/";
        }

        User currentUser = userRepository.findByUsername(principal.getName()).orElseThrow();
        model.addAttribute("log", log);
        model.addAttribute("myDrones", droneRepository.findByOwner(currentUser));
        return "edit-log";
    }

    @PostMapping("/logs/update/{id}")
    public String updateLog(@PathVariable Long id,
                            @RequestParam String locationName,
                            @RequestParam String description,
                            @RequestParam(required = false) Double latitude,
                            @RequestParam(required = false) Double longitude,
                            @RequestParam(required = false) Long droneId,
                            @RequestParam(value = "mediaFile", required = false) MultipartFile mediaFile,
                            Principal principal) throws IOException {
        if (principal == null) return "redirect:/login";

        FlightLog log = flightLogRepository.findById(id).orElse(null);
        if (log == null || log.getAuthor() == null || !log.getAuthor().getUsername().equals(principal.getName())) {
            return "redirect:/";
        }

        log.setLocationName(locationName);
        log.setDescription(description);
        log.setLatitude(latitude);
        log.setLongitude(longitude);

        if (droneId != null) {
            droneRepository.findById(droneId).ifPresent(log::setDrone);
        } else {
            log.setDrone(null);
        }

        if (mediaFile != null && !mediaFile.isEmpty()) {
            deleteOldMediaFile(log.getMediaUrl());
            saveMediaFile(mediaFile, log);
        }

        flightLogRepository.save(log);
        return "redirect:/";
    }

    @PostMapping("/logs/delete/{id}")
    public String deleteLog(@PathVariable Long id, Principal principal) {
        if (principal == null) return "redirect:/login";

        FlightLog log = flightLogRepository.findById(id).orElse(null);
        if (log != null && log.getAuthor() != null && log.getAuthor().getUsername().equals(principal.getName())) {
            List<User> allUsers = userRepository.findAll();
            for (User u : allUsers) {
                if (u.getFavoriteLogs().removeIf(fav -> fav.getId().equals(id))) {
                    userRepository.save(u);
                }
            }
            log.getLikedByUsers().clear();
            flightLogRepository.save(log);

            deleteOldMediaFile(log.getMediaUrl());
            flightLogRepository.delete(log);
        }
        return "redirect:/";
    }

    private void saveMediaFile(MultipartFile mediaFile, FlightLog log) throws IOException {
        Path uploadDir = Paths.get("uploads");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        String filename = UUID.randomUUID() + "_" + mediaFile.getOriginalFilename();
        Path filePath = uploadDir.resolve(filename);
        Files.copy(mediaFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        log.setMediaUrl("/uploads/" + filename);
        String contentType = mediaFile.getContentType();
        if (contentType != null && contentType.startsWith("video/")) {
            log.setMediaType("VIDEO");
        } else {
            log.setMediaType("IMAGE");
        }
    }

    private void deleteOldMediaFile(String mediaUrl) {
        if (mediaUrl != null && mediaUrl.startsWith("/uploads/")) {
            try {
                Path oldFile = Paths.get("uploads").resolve(mediaUrl.replace("/uploads/", ""));
                Files.deleteIfExists(oldFile);
            } catch (IOException ignored) {
            }
        }
    }
}