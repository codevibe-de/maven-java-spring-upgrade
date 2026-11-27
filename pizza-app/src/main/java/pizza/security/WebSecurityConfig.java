package pizza.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import pizza.auth.MyUserDetailsService;
import pizza.auth.WhoAmIController;
import pizza.customer.CustomerService;
import pizza.order.OrderRestController;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // @formatter:off - the indentation shows the structure of the old .and() chain
        http
                .authorizeRequests()
                    .antMatchers(GET, WhoAmIController.ME_ENDPOINT).permitAll()
                    .antMatchers(GET, OrderRestController.GREETING_ENDPOINT).permitAll()
                    .antMatchers(GET, OrderRestController.OFFERS_ENDPOINT).permitAll()
                    .antMatchers(POST, OrderRestController.PLACE_ORDER_ENDPOINT).hasRole("CUSTOMER")
                    .antMatchers(GET, OrderRestController.GET_MANY_FOR_CUSTOMER_ENDPOINT).hasRole("CUSTOMER")
                    .antMatchers(GET, OrderRestController.GET_LATEST_FOR_CUSTOMER_ENDPOINT).hasRole("CUSTOMER")
                    .anyRequest().hasRole("ADMIN")
                .and()
                .httpBasic()
                .and()
                .csrf().disable(); // DEV ONLY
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
