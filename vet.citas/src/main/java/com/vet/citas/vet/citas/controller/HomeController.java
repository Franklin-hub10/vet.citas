package com.vet.citas.vet.citas.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index(){
        return "index";
    }

    @GetMapping("/home")
    public String home(Authentication a){
        // Mostrar el panel con los dos “cuadros” (Mascotas y Citas)
        return "home";
    }
}
