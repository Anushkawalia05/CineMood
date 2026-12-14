package cinemood.model;

public record Account(long id, String name, String email, String role, String passwordHash, boolean emailVerified) {}
