package com.onandon.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the React app's index.html for client-side routes (/, /gym, /food...). */
@Controller
public class SpaForwardingController {
    @GetMapping({"/", "/gym", "/food", "/today"})
    public String index() {
        return "forward:/index.html";
    }
}
