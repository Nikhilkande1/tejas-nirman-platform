package com.tejasnirman.authorization;

import com.tejasnirman.identity.PlatformRolePort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class PlatformRoleAdapter implements PlatformRolePort {
    private final PlatformAuthorizationService platformAuth;

    public PlatformRoleAdapter(PlatformAuthorizationService platformAuth) {
        this.platformAuth = platformAuth;
    }

    @Override
    public List<String> listPlatformRoles(UUID userId) {
        return platformAuth.listRoles(userId);
    }
}
