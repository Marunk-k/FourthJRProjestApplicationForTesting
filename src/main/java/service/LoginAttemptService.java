package service;

import entity.LoginAttempt;

import java.util.Optional;
import java.util.UUID;

public interface LoginAttemptService {
    Optional<LoginAttempt> findByLogin(String login);
    void save(LoginAttempt attempt);
    void reset(LoginAttempt attempt);
    void increment(LoginAttempt attempt);
}
