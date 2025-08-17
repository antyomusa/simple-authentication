package antyomusa.simple.authentication.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/backoffice")
public class BackOfficeController {

    @GetMapping()
    public String getBackOffice() {
        return "welcome to backoffice";
    }
}
