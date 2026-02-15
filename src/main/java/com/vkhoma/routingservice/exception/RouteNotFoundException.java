package com.vkhoma.routingservice.exception;

public class RouteNotFoundException extends RuntimeException {

    public RouteNotFoundException(String from, String to) {
        super("No land route from " + from + " to " + to);
    }

}