package service;

import dao.RoleDao;
import dao.UserDao;
import entity.Role;
import entity.User;
import lombok.RequiredArgsConstructor;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class RoleService {
    private final RoleDao roleDao;

    public Role findRoleById(UUID id) {
        return roleDao.findById(id);
    }

}
