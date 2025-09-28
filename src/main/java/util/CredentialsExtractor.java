package util;

import dto.Credentials;
import jakarta.servlet.http.HttpServletRequest;

public class CredentialsExtractor {

    public Credentials extract(HttpServletRequest request) {
        String login = request.getParameter(WebConstants.LOGIN);
        String password = request.getParameter(WebConstants.PASSWORD);

        return Credentials.builder()
                .login(login)
                .password(password)
                .build();
    }
}
