package com.example.music_school.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUpdateUserRequest {

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный email")
    @Size(max = 200)
    private String email;

    @NotBlank(message = "Имя обязательно")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Фамилия обязательна")
    @Size(max = 100)
    private String lastName;

    @Size(max = 20)
    private String phone;

    @Size(min = 8, message = "Пароль должен содержать минимум 8 символов")
    @Pattern(
        regexp = "^(?=.*[A-Za-zА-Яа-яЁё])(?=.*\\d).+$",
        message = "Пароль должен содержать хотя бы одну букву и одну цифру"
    )
    private String newPassword;
}
