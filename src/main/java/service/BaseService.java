package service;

import org.hibernate.Session;

import java.util.function.Consumer;
import java.util.function.Function;

public interface BaseService {
    <T> T executeRead(Function<Session, T> function);
    void executeWrite(Consumer<Session> consumer);
}
