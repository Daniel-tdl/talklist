package br.com.jtech.tasklist.application.ports.output;

public interface DeleteTaskOutputGateway {
    void delete(String id);
    void deleteByTasklistId(String tasklistId);
}
