package dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Role;
import entity.Test;
import lombok.RequiredArgsConstructor;
import util.HibernateSessionFactoryUtil;

import java.util.UUID;

@RequiredArgsConstructor
public class RoleDao {

    private final ObjectMapper objectMapper;
    
    public Role findById(UUID roleId) {
        return HibernateSessionFactoryUtil.getSessionFactory().openSession().get(Role.class, roleId);
    }
}
