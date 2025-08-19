package org.example.exception.handlers;

public class Exceptions {
    public static class OrderNotFoundException extends RuntimeException {
        public OrderNotFoundException(String id) { super("Order not found: " + id); }
    }
    public static class DownstreamUnavailableException extends RuntimeException {
        public DownstreamUnavailableException(String service) { super(service + " unavailable"); }
    }
}
