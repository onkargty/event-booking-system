package com.eventbooking.controller;

import com.eventbooking.dto.ContactMessageRequest;
import com.eventbooking.dto.ContactMessageResponse;
import com.eventbooking.entity.ContactMessage;
import com.eventbooking.repository.ContactMessageRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
public class ContactController {
    private final ContactMessageRepository messages;

    public ContactController(ContactMessageRepository messages) {
        this.messages = messages;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactMessageResponse submit(@Valid @RequestBody ContactMessageRequest request) {
        ContactMessage message = new ContactMessage();
        message.setName(request.name().trim());
        message.setEmail(request.email().trim());
        message.setTopic(request.topic());
        message.setMessage(request.message().trim());
        ContactMessage saved = messages.save(message);
        return new ContactMessageResponse(
            saved.getId(),
            saved.getSubmittedAt(),
            "Message saved. An administrator can review it in the dashboard; no email has been sent."
        );
    }
}
