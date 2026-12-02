package com.example.service_b.event;

import com.example.service_b.generated.Message;

public record MessageProcessedEvent(Message message) {}
