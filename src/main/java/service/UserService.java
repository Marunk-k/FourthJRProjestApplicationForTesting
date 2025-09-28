package service;

import dto.Credentials;
import entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserService {
    void save(Credentials credentials);
    Optional<User> findUserByCredentials(Credentials credentials);
    boolean isExist(String login);
    User findUserByLogin(String login);
}
