package com.taniconnect.backend.dto;
import jakarta.validation.constraints.Pattern;
public record CallCreateRequest(@Pattern(regexp="AUDIO|VIDEO") String callType) {}
