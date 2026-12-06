/**
 * REST controllers — the HTTP entry points of the API.
 *
 * <p>Controllers stay thin: they validate input ({@code @Valid}), read the caller from the
 * {@code Authentication}, and delegate to the service layer. Errors are converted to HTTP
 * responses centrally by {@code GlobalExceptionHandler}.
 */
package com.sagar.hotelbooking.controller;
