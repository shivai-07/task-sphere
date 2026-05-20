package com.shashank.example.tasksphere.usersservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response returned to the client after a successful login or registration.
 *
 * The token is a signed JWT that must be included in the
 * Authorization header of every subsequent secured request:
 *   Authorization: Bearer <token>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;

    /** Convenience field so clients know the token type without parsing it. */
    @Builder.Default
    private String tokenType = "Bearer";

    /** Email of the authenticated user — useful for UI personalisation. */
    private String email;

    /** Role of the authenticated user. */
    private String role;

    /** Status message. */
    private String message;
}
