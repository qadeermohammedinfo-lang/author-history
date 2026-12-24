package com.example.history;   

 class InvalidPayloadException extends RuntimeException {
     InvalidPayloadException(String message) {
        super(message);
    }
}