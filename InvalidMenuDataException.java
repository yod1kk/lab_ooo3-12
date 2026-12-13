public class InvalidMenuDataException extends RuntimeException {
    private final String fieldName;
    private final Object invalidValue;

    public InvalidMenuDataException(String fieldName, Object invalidValue, String reason) {
        super(String.format("Некоректне значення для поля '%s' (%s): %s", fieldName, invalidValue, reason));
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;

    }
    public String getFieldName() {
        return fieldName;
    }
    public Object getInvalidValue() {
        return invalidValue;
    }
}
