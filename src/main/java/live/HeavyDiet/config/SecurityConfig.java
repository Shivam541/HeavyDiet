package live.HeavyDiet.config;

import live.HeavyDiet.model.User; // Assuming you have a User entity
import live.HeavyDiet.repository.UserRepository; // Your UserRepository
import live.HeavyDiet.repository.RoleRepository; // Your RoleRepository (optional if roles are simple)

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository; // Assuming you have a RoleRepository

    public SecurityConfig(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for simpler development with API, reconsider for production
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/public/**", "/oauth2/**", "/login**", "/", "/error").permitAll() // Allow public access to login, error, and OAuth2 flow
                        .anyRequest().authenticated() // All other requests require authentication
                )
                .formLogin(form -> form
                        .loginPage("/login") // You can create a custom login page if desired
                        .defaultSuccessUrl("/api/private/user-info", true) // Redirect after successful form login
                        .permitAll() // Allow everyone to access the login page
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login") // Use the same login page for OAuth2 if desired
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(oAuth2UserService()) // Custom user service to handle user details for OAuth2
                        )
                        .successHandler(oauth2AuthenticationSuccessHandler()) // Handle successful OAuth2 login
                );
        return http.build();
    }

    // --- Authentication Providers ---

    // For traditional username/password login
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // How Spring Security loads user details from your database for form login
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

            // Convert your User entity's roles to Spring Security GrantedAuthority
            List<GrantedAuthority> authorities = user.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority(role.getName()))
                    .collect(Collectors.toList());

            // Build Spring Security's UserDetails object
            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(), // Hashed password
                    authorities
            );
        };
    }

    // Password Encoder (BCrypt is recommended)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // --- OAuth2 User Service ---

    // Custom OAuth2UserService to process user details after successful Google login
    @Bean
    public OAuth2UserService<OAuth2UserRequest, OAuth2User> oAuth2UserService() {
        return new DefaultOAuth2UserService() {
            @Override
            public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
                OAuth2User oauth2User = super.loadUser(userRequest);

                String email = oauth2User.getAttribute("email");
                String name = oauth2User.getAttribute("name");
                String googleId = oauth2User.getName(); // This is the unique Google ID (sub claim)
                String profilePictureUrl = oauth2User.getAttribute("picture"); // Google profile picture

                // Find or create user in your database
                User user = userRepository.findByGoogleId(googleId)
                        .orElseGet(() -> userRepository.findByEmail(email).orElse(null)); // Try to find by email if no Google ID yet

                if (user == null) {
                    // New user from Google login
                    user = new User();
                    user.setEmail(email);
                    user.setGoogleId(googleId);
                    user.setName(name);
                    user.setProfilePictureUrl(profilePictureUrl);
                    // Assign default role, e.g., 'ROLE_USER'
                    User finalUser = user;
                    roleRepository.findByName("ROLE_USER").ifPresent(role -> finalUser.setRoles(Collections.singleton(role)));
                } else {
                    // Existing user, update details if necessary
                    user.setName(name);
                    user.setProfilePictureUrl(profilePictureUrl);
                    // Ensure Google ID is set if user existed by email before
                    if (user.getGoogleId() == null) {
                        user.setGoogleId(googleId);
                    }
                }
                userRepository.save(user); // Save or update user

                // Construct a Spring Security OAuth2User with your application's authorities
                Set<GrantedAuthority> authorities = user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toSet());

                return new DefaultOAuth2User(authorities, oauth2User.getAttributes(), "name"); // "name" is the attribute key for the user's name
            }
        };
    }

    // Custom success handler for redirecting after successful OAuth2 login
    @Bean
    public AuthenticationSuccessHandler oauth2AuthenticationSuccessHandler() {
        return new SimpleUrlAuthenticationSuccessHandler("/api/private/user-info"); // Redirect to a page or API endpoint after login
    }
}