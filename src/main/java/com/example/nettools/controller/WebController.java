package com.example.nettools.controller;

import com.example.nettools.model.CommandRequest;
import com.example.nettools.model.CommandResult;
import com.example.nettools.model.ToolType;
import com.example.nettools.service.NetworkCommandService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class WebController {

    private final NetworkCommandService commandService;

    public WebController(NetworkCommandService commandService) {
        this.commandService = commandService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("request", defaultRequest());
        model.addAttribute("tools", ToolType.values());
        return "index";
    }

    @PostMapping("/run")
    public String run(
        @Valid @ModelAttribute("request") CommandRequest request,
        BindingResult bindingResult,
        Model model
    ) {
        model.addAttribute("tools", ToolType.values());

        if (bindingResult.hasErrors()) {
            return "index";
        }

        try {
            CommandResult result = commandService.execute(request);
            model.addAttribute("result", result);
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("request.invalid", ex.getMessage());
        }

        return "index";
    }

    private CommandRequest defaultRequest() {
        CommandRequest request = new CommandRequest();
        request.setTool(ToolType.PING);
        request.setCount(4);
        return request;
    }
}
