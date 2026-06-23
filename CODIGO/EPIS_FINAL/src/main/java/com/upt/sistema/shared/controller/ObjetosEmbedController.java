package com.upt.sistema.shared.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ObjetosEmbedController {

    @GetMapping("/objetos-embed")
    public String objetosEmbed() {
        return "objetos-embed";
    }
}
