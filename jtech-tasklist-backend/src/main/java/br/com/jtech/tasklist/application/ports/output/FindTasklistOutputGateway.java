package br.com.jtech.tasklist.application.ports.output;

import br.com.jtech.tasklist.application.core.domains.Tasklist;

import java.util.List;
import java.util.Optional;

public interface FindTasklistOutputGateway {
    List<Tasklist> findByUserId(String userId);
    Optional<Tasklist> findById(String id);
}
