package service;

import entity.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TestService {
    List<Test> getTests(String topicFilter);
    Set<String> getAllTopics();
    void save(Test test);
    void delete(UUID testId);
    Optional<Test> findById(UUID testId);
}
