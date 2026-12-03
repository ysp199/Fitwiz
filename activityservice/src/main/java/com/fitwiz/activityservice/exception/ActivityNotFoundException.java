package com.fitwiz.activityservice.exception;

public class ActivityNotFoundException extends RuntimeException{
    public ActivityNotFoundException(String id) {
        super("Activity not found with id: " + id);
    }
}
