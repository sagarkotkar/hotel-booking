/**
 * Data transfer objects: immutable Java records that define the JSON shape of API requests
 * and responses.
 *
 * <p>Request records carry Bean Validation annotations; response records have a static
 * {@code from(entity)} factory. Keeping these separate from the JPA entities means the API
 * never leaks internal fields (such as password hashes) or lazy-loading proxies.
 */
package com.sagar.hotelbooking.dto;
