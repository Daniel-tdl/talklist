package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.adapters.input.protocols.AuthResponse;

public interface RefreshTokenInputGateway {
    AuthResponse refresh(String refreshToken);
}
