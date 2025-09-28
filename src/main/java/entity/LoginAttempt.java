package entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "login_attempts")
public class LoginAttempt {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(name = "login", nullable = false, unique = true)
    private String login;

    @Column(name = "count_attempts", nullable = false)
    private int countAttempts = 0;

    @Column(name = "blocked_until")
    private LocalDateTime blockedUntil;

    public void incrementCountOfAttempts() {
        countAttempts++;
        if (countAttempts >= 3) {
            blockedUntil = LocalDateTime.now().plusMinutes(5);
        }
    }

    public boolean isBlocked() {
        return blockedUntil != null && LocalDateTime.now().isBefore(blockedUntil);
    }

    public boolean isBlockedExpired() {
        return blockedUntil != null && LocalDateTime.now().isAfter(blockedUntil);
    }

    public void reset() {
        countAttempts = 0;
        blockedUntil = null;
    }
}
