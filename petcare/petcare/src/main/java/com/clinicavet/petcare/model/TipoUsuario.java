package com.clinicavet.petcare.model;

public enum TipoUsuario {
    VETERINARIO("Veterinário"),
    ADMIN("Administrador"),
    CLIENTE("Cliente");

    private final String descricao;

    TipoUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}