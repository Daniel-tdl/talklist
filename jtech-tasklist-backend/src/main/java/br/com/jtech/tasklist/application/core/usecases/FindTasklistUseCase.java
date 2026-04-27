package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.FindTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.output.FindTasklistOutputGateway;

import java.util.List;

public class FindTasklistUseCase implements FindTasklistInputGateway {

    private final FindTasklistOutputGateway findTasklistOutputGateway;

    public FindTasklistUseCase(FindTasklistOutputGateway findTasklistOutputGateway) {
        this.findTasklistOutputGateway = findTasklistOutputGateway;
    }

    @Override
    public List<Tasklist> findByUserId(String userId) {
        return findTasklistOutputGateway.findByUserId(userId);
    }
}
