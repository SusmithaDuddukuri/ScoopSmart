package com.scoopsmart.controller;

import com.scoopsmart.model.ContactMessage;
import com.scoopsmart.model.Role;
import com.scoopsmart.repository.ContactRepository;
import com.scoopsmart.service.AccessService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ContactController {
    record Enquiry(@NotBlank @Size(max = 60) String name, @NotBlank @Email String email,
            @NotBlank @Size(max = 1000) String message) {}

    private final ContactRepository messages;
    private final AccessService access;

    public ContactController(ContactRepository messages, AccessService access) {
        this.messages = messages;
        this.access = access;
    }

    @PostMapping("/contact")
    public void send(@Valid @RequestBody Enquiry body) {
        messages.save(new ContactMessage(body.name(), body.email(), body.message()));
    }

    @GetMapping("/admin/messages")
    public List<ContactMessage> inbox(HttpSession session) {
        access.require(session, Role.ADMIN);
        return messages.findAll();
    }
}
