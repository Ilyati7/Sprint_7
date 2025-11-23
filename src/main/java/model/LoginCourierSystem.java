package model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginCourierSystem {
    private String login;
    private String password;

    public LoginCourierSystem(String login, String password) {
        this.login = login;
        this.password = password;
    }

    public LoginCourierSystem() {}
}