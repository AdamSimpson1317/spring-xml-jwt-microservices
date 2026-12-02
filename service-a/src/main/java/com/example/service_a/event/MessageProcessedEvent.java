package com.example.service_a.event;

import com.example.service_a.generated.Message;

public record MessageProcessedEvent(Message message) {}
