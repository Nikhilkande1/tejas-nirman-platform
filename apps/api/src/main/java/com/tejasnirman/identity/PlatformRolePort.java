package com.tejasnirman.identity;

import java.util.List;
import java.util.UUID;

public interface PlatformRolePort {
    List<String> listPlatformRoles(UUID userId);
}
