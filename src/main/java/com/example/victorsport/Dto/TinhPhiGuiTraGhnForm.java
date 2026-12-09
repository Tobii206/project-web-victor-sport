package com.example.victorsport.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record TinhPhiGuiTraGhnForm(
        @NotNull @Positive Integer tinh,
        @NotNull @Positive Integer huyen,
        @NotBlank @Pattern(regexp="[0-9]{1,20}") String xa) {}
