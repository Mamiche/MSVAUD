package ch.vaudoise.domain.client.model;

public enum ClientType {
    PERSON("person"),
    COMPANY("company");

    private final String value;

    ClientType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ClientType fromValue(String value) {
        for (ClientType type : ClientType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Type de client inconnu: " + value);
    }
}