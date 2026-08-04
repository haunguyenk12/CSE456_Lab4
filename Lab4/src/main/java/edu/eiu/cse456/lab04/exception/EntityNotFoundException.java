package edu.eiu.cse456.lab04.exception;

public class EntityNotFoundException extends RuntimeException {

    private final String entityName;
    private final Long entityId;

    public EntityNotFoundException(String entityName, Long entityId) {
        super(entityName + " not found with ID: " + entityId);
        this.entityName = entityName;
        this.entityId = entityId;
    }

    public String getEntityName() {
        return entityName;
    }

    public Long getEntityId() {
        return entityId;
    }
}
