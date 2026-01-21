package com.shop.apiservice.component;

import com.shop.apiservice.repository.CategoryRepository;
import com.shop.apiservice.repository.ProductRepository;
import com.shop.apiservice.repository.RoleRepository;
import com.shop.apiservice.repository.UserRepository;
import com.shop.shopcommon.constant.FieldName;
import com.shop.shopcommon.constant.ResourceName;
import com.shop.shopcommon.entity.Role;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MapperEntityResolver {
    private final PasswordEncoder passwordEncoder;
    private final ProductRepository productRepository;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final CategoryRepository categoryRepository;

    @Named("hashPassword")
    public String hashPassword(String password) {
        return (password == null || password.isBlank()) ? null : passwordEncoder.encode(password);
    }

    @Named("resolveRole")
    public Role resolveRole(String role) {
        if (role == null || role.isBlank()) return null;
        return roleRepository.findById(role)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.ROLE, FieldName.NAME, role));
    }
}
