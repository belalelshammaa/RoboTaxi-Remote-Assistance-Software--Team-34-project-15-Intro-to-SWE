package ras.domain;

/** A safe stop point offered for this interruption, with its walking distance from the vehicle. */
public record SafeStop(String name, String coordinates, Integer distanceMetres) { }
