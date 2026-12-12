package com.deshkar.crmapplication.web;

import com.deshkar.services.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
public class UiPageController {

    @Autowired
    AuthService authService;

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        log.info("Rendering login page");
//        authService.login()
        return "login";
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup";
    }

    @GetMapping({"/app", "/app/{section}"})
    public String app(@PathVariable(required = false) String section, Model model) {
        model.addAttribute("activeSection", section == null ? "dashboard" : section);
        return "app";
    }
    @GetMapping("/app/{section}/{subSection}")
    public String appWithSubSection(@PathVariable String section, @PathVariable String subSection, Model model) {
        model.addAttribute("activeSection", section);
        model.addAttribute("activeSubSection", subSection);
        return "app";
    }

    @GetMapping("/app/customers")
    public String customers(Model model) {
        model.addAttribute("pageTitle", "Customers");
        return "customers";
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @AuthenticationPrincipal UserDetails user,
            Model model) {
        log.info("Rendering dashboard page for user: {}", user.getUsername());
        model.addAttribute("username", user.getUsername());

        return "dashboard";
    }
}
