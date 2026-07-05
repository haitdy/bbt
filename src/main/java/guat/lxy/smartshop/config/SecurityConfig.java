package guat.lxy.smartshop.config;

import guat.lxy.smartshop.service.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.DefaultHttpFirewall;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private MyUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    // 放宽防火墙（课程项目，DefaultHttpFirewall 不会拦截正常请求）
    @Bean
    public HttpFirewall httpFirewall() {
        return new DefaultHttpFirewall();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeRequests()
                // 静态资源允许所有人访问
                .antMatchers("/css/**", "/js/**", "/img/**", "/goodsPic/**").permitAll()
                // 登录页允许所有人访问
                .antMatchers("/login").permitAll()
                // 商品列表所有人都能看
                .antMatchers("/product/list").permitAll()
                // 商品增删改只有管理员能操作
                .antMatchers("/product/add/**").hasRole("admin")
                .antMatchers("/product/edit/**").hasRole("admin")
                .antMatchers("/product/delete/**").hasRole("admin")
                .antMatchers("/product/uploadImage/**").hasRole("admin")
                // 分类管理只有管理员能访问
                .antMatchers("/category/**").hasRole("admin")
                // 其他所有页面都需要登录
                .anyRequest().authenticated()
                .and()
                .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/")
                .permitAll()
                .and()
                .logout()
                .logoutSuccessUrl("/login")
                .permitAll()
                .and()
                .headers().frameOptions().sameOrigin()
                .and()
                .csrf().disable();

        return http.build();
    }
}