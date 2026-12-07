
package co.edu.uniminuto.security;

import co.edu.uniminuto.dao.UserRepository;
import co.edu.uniminuto.entity.User;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication
    .UsernamePasswordAuthenticationToken;

import org.springframework.security.core.authority
    .SimpleGrantedAuthority;

import org.springframework.security.core.context
    .SecurityContextHolder;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository users;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository users) {

        this.jwtService = jwtService;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            try {

                Long userId = jwtService.extractUserId(
                    header.substring(7));

                User user = users
                    .findByIdAndActiveTrue(userId)
                    .orElse(null);

                if (user != null && jwtService.matchesPassword(
                        header.substring(7),
                        user.getPassword())) {

                    var authorities = List.of(
                        new SimpleGrantedAuthority(
                            "ROLE_" + user.getRole().getName()
                        )
                    );

                    var authentication =
                        new UsernamePasswordAuthenticationToken(
                            user.getId(),
                            null,
                            authorities
                        );

                    SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
                }

            } catch (JwtException | IllegalArgumentException ex) {

                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(request, response);
    }
}
