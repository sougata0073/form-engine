package com.sougata.auth_service.controller;

import com.sougata.form_engine.constant.SessionAttributeNames;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/auth")
public class AuthenticationController {

    @GetMapping("oauth2/login/google")
    public void googleLogin(
            @RequestParam(name = "returnUrl", required = false) String returnUrl,
            @RequestParam(name = "redirectUrl", required = false) String redirectUrl,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        request.getSession().setAttribute(SessionAttributeNames.RETURN_URL, returnUrl);
        request.getSession().setAttribute(SessionAttributeNames.REDIRECT_URL, redirectUrl);

        response.sendRedirect("/oauth2/authorization/google");
    }

}
