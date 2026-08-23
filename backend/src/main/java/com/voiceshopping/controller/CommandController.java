package com.voiceshopping.controller;

import com.voiceshopping.dto.CommandRequest;
import com.voiceshopping.dto.CommandResponse;
import com.voiceshopping.service.CommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commands")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CommandController {

    private final CommandService commandService;

    @PostMapping
    public CommandResponse processCommand(@RequestBody CommandRequest request) {
        return commandService.process(request);
    }
}
