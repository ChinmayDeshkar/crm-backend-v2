package com.deshkar.crmapplication.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class UiPageController {

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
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
}
