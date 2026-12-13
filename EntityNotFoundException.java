public class EntityNotFoundException extends RestaurantException {
    private final String entityName;
    private final int entityId;

    public EntityNotFoundException(String entityName, int entityId) {
        super(String.format("%s з ID #%d не знайдено у системі.", entityName, entityId));
        this.entityName = entityName;
        this.entityId = entityId;
    }
    public String getEntityName() {
    return entityName;
}

    public int getEntityId() {
    return entityId;
    }
}

