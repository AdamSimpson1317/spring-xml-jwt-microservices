package com.example.service_a.service;

@FunctionalInterface
public interface JitterGenerator {

    long apply(long delay);
}
