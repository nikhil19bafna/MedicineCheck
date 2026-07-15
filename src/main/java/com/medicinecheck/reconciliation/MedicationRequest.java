package com.medicinecheck.reconciliation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record MedicationRequest(
        @NotBlank String id,
        @NotBlank String name,
        @NotBlank String activeIngredient,
        @NotBlank String therapeuticClass,
        @NotBlank String dose,
        @Min(1) @Max(12) int frequencyPerDay,
        @NotBlank String prescriber,
        String route,
        List<@Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "must use HH:mm 24-hour time") String> scheduledTimes,
        String pharmacy,
        @Min(0) Integer lastFilledDaysAgo,
        @Min(1) Integer daysSupply
) {
    public MedicationRequest {
        route = route == null || route.isBlank() ? "oral" : route;
        scheduledTimes = scheduledTimes == null ? List.of() : List.copyOf(scheduledTimes);
    }
}
