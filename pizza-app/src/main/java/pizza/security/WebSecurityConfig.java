package pizza.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pizza.assistant.AssistantController;
import pizza.auth.MyUserDetailsService;
import pizza.auth.WhoAmIController;
import pizza.customer.CustomerService;
import pizza.order.OrderRestController;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // @formatter:off
        http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(GET, WhoAmIController.ME_ENDPOINT).permitAll()
                        .requestMatchers(GET, OrderRestController.GREETING_ENDPOINT).permitAll()
                        .requestMatchers(GET, OrderRestController.OFFERS_ENDPOINT).permitAll()
                        .requestMatchers(POST, OrderRestController.PLACE_ORDER_ENDPOINT).hasRole("CUSTOMER")
                        .requestMatchers(GET, OrderRestController.GET_MANY_FOR_CUSTOMER_ENDPOINT).hasRole("CUSTOMER")
                        .requestMatchers(GET, OrderRestController.GET_LATEST_FOR_CUSTOMER_ENDPOINT).hasRole("CUSTOMER")
                        // every call costs money at the model provider: customers and admins only
                        .requestMatchers(POST, AssistantController.ASSISTANT_ENDPOINT).hasAnyRole("CUSTOMER", "ADMIN")
                        // the MCP server (/mcp) falls under anyRequest: ADMIN only
                        .anyRequest().hasRole("ADMIN"))
                .httpBasic(withDefaults())
                .csrf(csrf -> csrf.disable()); // DEV ONLY
        return http.build();
        // @formatter:on
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService pizzaUserDetailsService(CustomerService customerService, PasswordEncoder passwordEncoder) {
        return new MyUserDetailsService(customerService, passwordEncoder);
    }
}
