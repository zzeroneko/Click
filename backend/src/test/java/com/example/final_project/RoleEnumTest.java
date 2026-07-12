package com.example.final_project;

import com.example.final_project.domain.Role;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoleEnumTest {
    @Test
    void guestRoleNameShouldBeConstant() {
        assertEquals("ROLE_GUEST", Role.ROLE_GUEST.name());
    }
}
