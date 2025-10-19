package ch.vaudoise.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RedirectController {
    @Operation(hidden = true)
    @GetMapping(path = "/")
    public String index() {
        return "redirect:swagger-ui.html";
    }
}