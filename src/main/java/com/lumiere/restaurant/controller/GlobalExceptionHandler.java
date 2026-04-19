package com.lumiere.restaurant.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Global exception handler — converts uncaught exceptions into a friendly error page
 * instead of Spring Boot's Whitelabel Error Page.
 *
 * <p>Also logs the error so the developer can see the root cause in console output.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles missing required request parameters (e.g. token not in URL).
     * Returns a customer-friendly session-error page for /customer/** paths,
     * or a generic error page for admin/staff paths.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleMissingParam(MissingServletRequestParameterException ex,
                                     jakarta.servlet.http.HttpServletRequest request,
                                     Model model) {
        log.warn("Missing parameter [{}] on {}", ex.getParameterName(), request.getRequestURI());
        if (request.getRequestURI().startsWith("/customer")) {
            model.addAttribute("errorTitle", "Missing QR Code");
            model.addAttribute("errorMessage",
                    "Please scan the QR code at your table to access the menu.");
            return "customer/session-error";
        }
        model.addAttribute("errorTitle", "Bad Request");
        model.addAttribute("errorMessage", "Required parameter missing: " + ex.getParameterName());
        return "error/general";
    }

    /**
     * Fallback handler for all other exceptions.
     * Logs the full stack trace and shows a generic error page.
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneral(Exception ex,
                                jakarta.servlet.http.HttpServletRequest request,
                                Model model) {
        log.error("Unhandled exception on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        model.addAttribute("errorTitle", "Something went wrong");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorType", ex.getClass().getSimpleName());
        model.addAttribute("requestUri", request.getRequestURI());
        return "error/general";
    }
}
