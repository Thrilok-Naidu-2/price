package com.marksandspencer.stackTest.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.validation.constraints.NotNull;

@Configuration("SecurityConfig")
@ConfigurationProperties(prefix = "security")
public class SecurityConfig {

    private User user = new User();

    public class User {
        @NotNull
        private String name;

        @NotNull
        private String password;

        public String getName() {
            return name;
        }

        public void setName(final String name) {
            this.name = name;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(final String password) {
            this.password = password;
        }
    }

    public User getUser() {
        return user;
    }

    public void setUser(final User user) {
        this.user = user;
    }

}
