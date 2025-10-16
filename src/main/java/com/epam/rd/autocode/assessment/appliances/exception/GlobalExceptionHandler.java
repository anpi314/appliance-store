package com.epam.rd.autocode.assessment.appliances.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 404 Not Found
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/404";
    }

    /**
     * 500 Internal Server Error
     */
    @ExceptionHandler(InternalServerException.class)
    public String handleInternalServerError(InternalServerException ex, Model model) {
        System.err.println("Internal server error: " + ex.getMessage());
        ex.printStackTrace();
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/500";
    }

    /**
     * 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        System.err.println("Unexpected error occurred: " + ex.getMessage());
        ex.printStackTrace();
        model.addAttribute("errorMessage", "An unexpected error occurred. Please try again later.");
        return "error/500";
    }

    /**
     * 409 Conflict
     */
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public String handleResourceAlreadyExists(ResourceAlreadyExistsException ex,
                                              RedirectAttributes redirectAttributes,
                                              HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return getRedirectUrl(request);
    }

    /**
     * 400 Bad Request
     */
    @ExceptionHandler(InsufficientStockException.class)
    public String handleInsufficientStock(InsufficientStockException ex,
                                          RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "cart";
    }

    /**
     * 401 Unauthorized
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public String handleInvalidCredentials(InvalidCredentialsException ex,
                                           RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/login?error";
    }

    /**
     * 403 Forbidden
     */
    @ExceptionHandler(UnauthorizedAccessException.class)
    public String handleUnauthorizedAccess(UnauthorizedAccessException ex,
                                           RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/login";
    }


    @ExceptionHandler(ValidationException.class)
    public String handleValidation(ValidationException ex,
                                   RedirectAttributes redirectAttributes,
                                   HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return getRedirectUrl(request);
    }

    private String getRedirectUrl(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            return "redirect:" + referer.substring(referer.lastIndexOf("/"));
        }
        return "redirect:/";
    }
}