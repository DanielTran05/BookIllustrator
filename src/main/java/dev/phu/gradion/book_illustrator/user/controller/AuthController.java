package dev.phu.gradion.book_illustrator.user.controller;

import dev.phu.gradion.book_illustrator.user.dto.request.CreateSessionRequest;
import dev.phu.gradion.book_illustrator.user.dto.response.UserResponse;
import dev.phu.gradion.book_illustrator.user.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final SessionService sessionService;

    //POST   /api/auth/session
    //GET    /api/auth/me
    //DELETE /api/auth/session

    @PostMapping("/session")
    public ResponseEntity<UserResponse> createSession(
            @Valid @RequestBody CreateSessionRequest request,
            HttpServletResponse response
    ) {
        UserResponse user = sessionService.createSession(
                request,
                response
        );

        return ResponseEntity.ok(user);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                sessionService.getCurrentUser(request)
        );
    }

    @DeleteMapping("/session")
    public ResponseEntity<Void> deleteSession(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        sessionService.deleteSession(request, response);

        return ResponseEntity.noContent().build();
    }
}