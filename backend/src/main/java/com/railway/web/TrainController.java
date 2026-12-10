package com.railway.web;

import com.railway.domain.User;
import com.railway.service.TrainService;
import com.railway.web.dto.Dtos.TrainRequest;
import com.railway.web.dto.Dtos.TrainResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trains")
public class TrainController {

    private final TrainService trains;

    public TrainController(TrainService trains) {
        this.trains = trains;
    }

    @GetMapping
    public List<TrainResponse> search(@RequestParam(required = false) String search) {
        return trains.search(search);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrainResponse add(@RequestAttribute(AuthInterceptor.USER_ATTR) User user,
                             @Valid @RequestBody TrainRequest r) {
        requireAdmin(user);
        return trains.add(r);
    }

    @DeleteMapping("/{trainNumber}")
    public Map<String, String> delete(@RequestAttribute(AuthInterceptor.USER_ATTR) User user,
                                      @PathVariable int trainNumber) {
        requireAdmin(user);
        trains.delete(trainNumber);
        return Map.of("message", "Train deleted.");
    }

    static void requireAdmin(User user) {
        if (!user.isAdmin()) {
            throw ApiException.forbidden("Admin access required.");
        }
    }
}
