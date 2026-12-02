package com.hedeore.cgl.frontend.message;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final BackendClient backendClient;

    public HomeController(BackendClient backendClient) {
        this.backendClient = backendClient;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("messages", backendClient.getMessages());
        return "index";
    }
}
