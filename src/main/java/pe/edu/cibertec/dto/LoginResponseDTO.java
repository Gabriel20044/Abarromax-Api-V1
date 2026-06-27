package pe.edu.cibertec.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private boolean success;
    private String message;
    private String token;
    private String username;
    private String role;

    public static LoginResponseDTO successful(String username, String role) {
        return new LoginResponseDTO(true, "Login exitoso", null, username, role);
    }

    public static LoginResponseDTO error(String message) {
        return new LoginResponseDTO(false, message, null, null, null);
    }
}