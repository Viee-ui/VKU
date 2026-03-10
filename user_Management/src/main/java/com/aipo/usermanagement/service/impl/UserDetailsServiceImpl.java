package com.aipo.usermanagement.service.impl;

import com.aipo.usermanagement.entity.TurbineUser;
import com.aipo.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * UserDetailsServiceImpl - Tích hợp Spring Security với database
 *
 * Spring Security gọi loadUserByUsername() khi user đăng nhập.
 * Class này lấy thông tin user từ DB và trả về UserDetails
 * để Spring Security kiểm tra mật khẩu và phân quyền.
 */
@Service("userDetailsService")
@Transactional(readOnly = true)
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Autowired
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Load thông tin user theo login name
     * Được Spring Security gọi tự động khi login
     *
     * @param loginName  Tên đăng nhập từ form login
     * @return UserDetails chứa thông tin xác thực
     * @throws UsernameNotFoundException Nếu không tìm thấy user
     */
    @Override
    public UserDetails loadUserByUsername(String loginName) throws UsernameNotFoundException {

        // Tìm user trong database
        TurbineUser user = userRepository.findByLoginName(loginName)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with login name: " + loginName));

        // Xây dựng danh sách quyền (GrantedAuthority)
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER")); // Mọi user đều có ROLE_USER

        // Admin có thêm ROLE_ADMIN
        if ("T".equals(user.getIsAdmin())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }

        // Trả về Spring Security UserDetails
        // Tham số: username, password (đã mã hóa), enabled, ...4 flags..., authorities
        return new org.springframework.security.core.userdetails.User(
                user.getLoginName(),
                user.getPasswordValue(),
                "F".equals(user.getDisabled()),  // enabled: true nếu chưa bị disable
                true,   // accountNonExpired
                true,   // credentialsNonExpired
                true,   // accountNonLocked
                authorities
        );
    }
}
