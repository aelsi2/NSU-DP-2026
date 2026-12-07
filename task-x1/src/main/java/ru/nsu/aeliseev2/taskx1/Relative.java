package ru.nsu.aeliseev2.taskx1;

import java.util.Objects;

public record Relative(PersonKey key, Gender gender) {

    public static Relative from(PersonKey key) {
        return Relative.from(key, null);
    }

    public static Relative from(PersonKey key, Gender gender) {
        if (key == null) {
            return null;
        }
        return new Relative(key, gender);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return key == null;
        }
        if (!(o instanceof Relative)) {
            return false;
        }
        if (key == null) {
            return ((Relative)o).key == null;
        }
        return key.equals(((Relative)o).key);
    }
}
