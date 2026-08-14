package dev.phu.gradion.book_illustrator.user.service;

import dev.phu.gradion.book_illustrator.user.dto.request.CreateSessionRequest;
import dev.phu.gradion.book_illustrator.user.dto.response.UserResponse;
import dev.phu.gradion.book_illustrator.user.entity.Session;
import dev.phu.gradion.book_illustrator.user.entity.User;
import dev.phu.gradion.book_illustrator.user.exception.InvalidSessionException;
import dev.phu.gradion.book_illustrator.user.repository.SessionRepository;
import dev.phu.gradion.book_illustrator.user.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {

    private static final String SESSION_COOKIE = "SESSION_ID";
    private static final long SESSION_DURATION_HOURS = 24;

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;

    @Transactional
    public UserResponse createSession(
            CreateSessionRequest request,
            HttpServletResponse response
    ) {
        User user = userRepository
                .findByEmail(request.email())
                .orElseGet(() -> createUser(request));

        Instant expiresAt = Instant.now()
                .plus(SESSION_DURATION_HOURS, ChronoUnit.HOURS);

        Session session = Session.builder()
                .user(user)
                .expiresAt(expiresAt)
                .build();

        // Lưu vào DB để lấy được ID chính thức
        session = sessionRepository.save(session);

        // Lấy ID chính thức (UUID) chuyển thành String và đưa cho Cookie
        addSessionCookie(response, session.getId().toString(), expiresAt);

        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(
            HttpServletRequest request
    ) {
        Session session = getValidSession(request);
        return toResponse(session.getUser());
    }

    @Transactional(readOnly = true)
    public Long getCurrentUserId(HttpServletRequest request) {
        return getValidSession(request)
                .getUser()
                .getId();
    }

    @Transactional
    public void deleteSession(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String sessionId = getSessionId(request);

        if (sessionId != null) {
            sessionRepository.deleteById(UUID.fromString(sessionId));
        }

        clearSessionCookie(response);
    }

    private User createUser(
            CreateSessionRequest request
    ) {
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .build();

        return userRepository.save(user);
    }

    private Session getValidSession(HttpServletRequest request) {
        String sessionId = getSessionId(request);

        if (sessionId == null) {
            throw new InvalidSessionException();
        }

        Session session = sessionRepository
                .findById(UUID.fromString(sessionId))
                .orElseThrow(InvalidSessionException::new);

        if (session.getExpiresAt().isBefore(Instant.now())) {
            sessionRepository.delete(session);
            throw new InvalidSessionException();
        }

        return session;
    }

    private String getSessionId(
            HttpServletRequest request
    ) {
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (SESSION_COOKIE.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }

    private void addSessionCookie(
            HttpServletResponse response,
            String sessionId,
            Instant expiresAt
    ) {
        ResponseCookie cookie = ResponseCookie
                .from(SESSION_COOKIE, sessionId)
                .httpOnly(true)
                .secure(false) // localhost
                .path("/")
                .maxAge(
                        Math.max(
                                0,
                                expiresAt.getEpochSecond()
                                        - Instant.now().getEpochSecond()
                        )
                )
                .sameSite("Lax")
                .build();

        response.addHeader(
                "Set-Cookie",
                cookie.toString()
        );
    }

    private void clearSessionCookie(
            HttpServletResponse response
    ) {
        ResponseCookie cookie = ResponseCookie
                .from(SESSION_COOKIE, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        response.addHeader(
                "Set-Cookie",
                cookie.toString()
        );
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}