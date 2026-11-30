package com.example.service_a.service;

@FunctionalInterface
public interface Sleeper {

    void sleep(long milliseconds) throws InterruptedException;
}
