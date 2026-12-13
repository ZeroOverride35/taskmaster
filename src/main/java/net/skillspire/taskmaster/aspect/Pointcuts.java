package net.skillspire.taskmaster.aspect;



public class Pointcuts {

    public static final String SERVICE_METHODS =
            "execution(* net.skillspire.taskmaster.service.TaskService.*(..))";

    public static final String REPOSITORY_METHODS =
            "execution(* net.skillspire.taskmaster.repository.TaskRepository.*(..))";
}
