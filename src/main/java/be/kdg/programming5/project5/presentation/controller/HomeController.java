package be.kdg.programming5.project5.presentation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String showLanding() {
        // this should match src/main/resources/templates/landing.html
        return "landing";
    }
}