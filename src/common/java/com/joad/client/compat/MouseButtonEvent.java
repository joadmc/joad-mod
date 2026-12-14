package com.joad.client.compat;

/** Para versiones anteriores a 1.21.9, que no tienen net.minecraft.client.input.MouseButtonEvent. */
public record MouseButtonEvent(double x, double y, int button) {}
