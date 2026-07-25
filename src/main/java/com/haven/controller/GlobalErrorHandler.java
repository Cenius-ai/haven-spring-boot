package com.haven.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
public class GlobalErrorHandler implements ErrorController {

    private static final Logger log = LoggerFactory.getLogger(GlobalErrorHandler.class);

    @RequestMapping("/error")
    public Object handleError(HttpServletRequest request, Model model) {
        Object statusObj = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = statusObj != null ? Integer.parseInt(statusObj.toString()) : 500;

        // For API requests, return JSON
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE)) {
            return ResponseEntity.status(status).body(Map.of(
                    "status", status,
                    "error", HttpStatus.valueOf(status).getReasonPhrase()
            ));
        }

        log.warn("Error {} on path {}", status, request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));

        model.addAttribute("status", status);
        model.addAttribute("message", switch (status) {
            case 404 -> "The page you're looking for doesn't exist.";
            case 400 -> "The request was invalid.";
            case 500 -> "Something went wrong on our end. Please try again.";
            default -> "An unexpected error occurred.";
        });
        return "error";
    }
}
