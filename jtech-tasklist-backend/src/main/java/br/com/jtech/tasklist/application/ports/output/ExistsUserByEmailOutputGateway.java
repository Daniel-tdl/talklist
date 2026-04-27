package br.com.jtech.tasklist.application.ports.output;

public interface ExistsUserByEmailOutputGateway {
    boolean existsByEmail(String email);
}
