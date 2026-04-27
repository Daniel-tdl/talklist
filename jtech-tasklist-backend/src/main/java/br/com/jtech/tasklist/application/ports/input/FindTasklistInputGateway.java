package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.application.core.domains.Tasklist;

import java.util.List;

public interface FindTasklistInputGateway {
    List<Tasklist> findByUserId(String userId);
}
