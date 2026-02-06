package be.kdg.programming5.project5.presentation.controller;

import be.kdg.programming5.project5.exception.PatientNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataAccessException.class)
    public String handleDatabaseException(DataAccessException ex, Model model) {
        log.error("Database exception occurred", ex);
        model.addAttribute("errorMessage", "A database error occurred.");
        model.addAttribute("details", ex.getMostSpecificCause().getMessage());
        return "error/database-error";
    }

    @ExceptionHandler(PatientNotFoundException.class)
    public String handlePatientNotFound(PatientNotFoundException ex, Model model) {
        log.warn("Patient not found", ex);
        model.addAttribute("errorMessage", "Patient not found");
        model.addAttribute("details", ex.getMessage());
        return "error/general-error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, Model model) {
        log.error("Unhandled exception occurred", ex);
        model.addAttribute("errorMessage", "Something went wrong.");
        model.addAttribute("details", ex.getMessage());
        return "error/general-error";
    }
}