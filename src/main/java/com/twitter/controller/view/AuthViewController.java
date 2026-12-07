package com.twitter.controller.view;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.twitter.dto.auth.RegistrationRequest;
import com.twitter.exception.DuplicateFieldException;
import com.twitter.service.AuthService;
import com.twitter.service.UserService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthViewController {

    private final AuthService authService;
    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpServletResponse response, Model model) {
        try {
            String token = authService.login(username, password);
            response.addHeader(HttpHeaders.SET_COOKIE, authService.createTokenCookie(token).toString());
            return "redirect:/";
        }
        catch (AuthenticationException ex) {
            model.addAttribute("error", "Wrong username or password");
            model.addAttribute("username", username);
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegistrationRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationRequest form, BindingResult result) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.registerUser(form);
        } catch (DuplicateFieldException ex) {
            result.rejectValue(ex.getField(), "duplicate", ex.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }

}