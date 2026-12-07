package ru.nsu.aeliseev2.taskx1;

public sealed interface PersonKey {

    record Id(String value) implements PersonKey {
        @Override
        public String toString() {
            return value;
        }
    }

    record FullName(String firstName, String lastName) implements PersonKey {
        public FullName(String name) {
            this(getNameParts(name)[0], getNameParts(name)[1]);
        }

        private static String[] getNameParts(String name) {
            return name.trim().split("\\s+");
        }

        @Override
        public String toString() {
            return firstName + " " + lastName;
        }
    }
}
