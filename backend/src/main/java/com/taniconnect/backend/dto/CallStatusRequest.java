package com.taniconnect.backend.dto;
import jakarta.validation.constraints.Pattern;
public record CallStatusRequest(@Pattern(regexp="ONGOING|COMPLETED|REJECTED|CANCELLED") String status) {}
