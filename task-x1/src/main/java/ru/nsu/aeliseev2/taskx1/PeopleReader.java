package ru.nsu.aeliseev2.taskx1;

import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

public class PeopleReader implements AutoCloseable {
    private final XMLStreamReader reader;
    private final PeopleDatabase database;

    public PeopleReader(XMLStreamReader reader, PeopleDatabase database) {
        this.reader = reader;
        this.database = database;
    }

    public void readAll() throws XMLStreamException {
        for (; reader.hasNext(); reader.next()) {
            int eventType = reader.getEventType();
            if (eventType == XMLStreamConstants.START_ELEMENT) {
                break;
            }
        }
        if (reader.getEventType() != XMLStreamConstants.START_ELEMENT || !reader.getLocalName().equals("people")) {
            throw new RuntimeException("No root element");
        }
        for (reader.next(); reader.hasNext(); reader.next()) {
            int eventType = reader.getEventType();
            if (eventType == XMLStreamConstants.START_ELEMENT) {
                readPerson();
            } else if (eventType == XMLStreamConstants.END_ELEMENT) {
                break;
            }
        }
    }

    public PeopleDatabase getDatabase() {
        return database;
    }

    @Override
    public void close() throws Exception {
        reader.close();
    }

    private void readPerson() throws XMLStreamException {
        if (reader.getEventType() != XMLStreamConstants.START_ELEMENT || !reader.getLocalName().equals("person")) {
            throw new RuntimeException("Non-person in list: " + reader.getLocalName());
        }

        Person person = new Person();
        String fullName = reader.getAttributeValue(null, "name");
        String id = reader.getAttributeValue(null, "id");
        if (fullName != null) {
            person.setFullName(new PersonKey.FullName(fullName));
        }
        if (id != null) {
            person.setId(new PersonKey.Id(id));
        }

        for (reader.next(); reader.hasNext(); reader.next()) {
            int eventType = reader.getEventType();
            switch (eventType) {
                case XMLStreamConstants.START_ELEMENT:
                    switch (reader.getLocalName()) {
                        case "id":
                            readId(person);
                            break;
                        case "firstname":
                            readFirstName(person);
                            break;
                        case "family-name":
                        case "surname":
                            readLastName(person);
                            break;
                        case "fullname":
                            readFullName(person);
                            break;
                        case "gender":
                            readGender(person);
                            break;
                        case "wife":
                        case "husband":
                        case "spouce":
                            readSpouse(person);
                            break;
                        case "siblings":
                            readSiblings(person);
                            break;
                        case "children":
                            readChildren(person);
                            break;
                        case "father":
                        case "mother":
                        case "parent":
                            readParent(person);
                            break;
                        case "siblings-number":
                            readSiblingsNumber(person);
                            break;
                        case "children-number":
                            readChildrenNumber(person);
                            break;
                        default:
                            throw new RuntimeException("Invalid person property");
                    }
                    break;
                case XMLStreamConstants.END_ELEMENT:
                    database.addInfo(person);
                    return;
            }
        }
    }

    private void readId(Person person) throws XMLStreamException {
        String stringId = readTagWithValue();
        person.setId(new PersonKey.Id(stringId));
    }

    private void readFirstName(Person person) throws XMLStreamException {
        String stringName = readTagWithValue();
        person.setFirstName(stringName);
    }

    private void readLastName(Person person) throws XMLStreamException {
        String stringName = readTagWithValue();
        person.setLastName(stringName);
    }

    private void readFullName(Person person) throws XMLStreamException {
        for (reader.next(); reader.hasNext(); reader.next()) {
            int eventType = reader.getEventType();
            switch (eventType) {
                case XMLStreamConstants.START_ELEMENT:
                    switch (reader.getLocalName()) {
                        case "first":
                            person.setFirstName(readTagWithValue());
                            break;
                        case "family":
                            person.setLastName(readTagWithValue());
                            break;
                        default:
                            throw new RuntimeException("Invalid name part.");
                    }
                    break;
                case XMLStreamConstants.END_ELEMENT:
                    return;
            }
        }
    }

    private void readGender(Person person) throws XMLStreamException {
        String stringGender = readTagWithValue();
        switch (stringGender) {
            case "m":
            case "M":
            case "male":
                person.setGender(Gender.MALE);
                break;
            case "f":
            case "F":
            case "female":
                person.setGender(Gender.FEMALE);
                break;
            case null:
                break;
            default:
                throw new RuntimeException("Invalid gender");
        }
    }

    private void readSpouse(Person person) throws XMLStreamException {
        Gender gender;
        switch (reader.getLocalName()) {
            case "wife":
                gender = Gender.FEMALE;
                break;
            case "husband":
                gender = Gender.MALE;
                break;
            case "spouce":
                gender = null;
                break;
            default:
                throw new RuntimeException("Invalid spouse.");
        }


        PersonKey spouseKey = makePersonKey(readTagWithValue());
        person.addSpouse(Relative.from(spouseKey, gender));
    }

    private void readSiblingsNumber(Person person) throws XMLStreamException {
        String value = readTagWithValue();
        if (value == null) {
            return;
        }
        person.siblingsNumber = Integer.parseInt(value);
    }

    private void readChildrenNumber(Person person) throws XMLStreamException {
        String value = readTagWithValue();
        if (value == null) {
            return;
        }
        person.childrenNumber = Integer.parseInt(value);
    }

    private void readSiblings(Person person) throws XMLStreamException {
        String value = reader.getAttributeValue(null, "value");
        if (value == null) {
            value = reader.getAttributeValue(null, "val");
        }
        if (value == null) {
            value = reader.getAttributeValue(null, "id");
        }

        if (value != null) {
            if (value.matches(".*\\d.*")) {
                for (String id : value.split("\\s+")) {
                    person.addSibling(Relative.from(makePersonKey(id)));
                }
            } else {
                person.addSibling(Relative.from(makePersonKey(value)));
            }
        }

        for (reader.next(); reader.hasNext(); reader.next()) {
            int eventType = reader.getEventType();
            switch (eventType) {
                case XMLStreamConstants.START_ELEMENT:
                    PersonKey siblingKey;
                    Gender gender;
                    switch (reader.getLocalName()) {
                        case "brother":
                            siblingKey = makePersonKey(readTagWithValue());
                            gender = Gender.MALE;
                            break;
                        case "sister":
                            siblingKey = makePersonKey(readTagWithValue());
                            gender = Gender.FEMALE;
                            break;
                        case "sibling":
                            siblingKey = makePersonKey(readTagWithValue());
                            gender = null;
                            break;
                        default:
                            throw new RuntimeException("Invalid sibling.");
                    }
                    person.addSibling(Relative.from(siblingKey, gender));
                    break;
                case XMLStreamConstants.END_ELEMENT:
                    return;
            }
        }
    }

    private void readChildren(Person person) throws XMLStreamException {
        String value = reader.getAttributeValue(null, "value");
        if (value == null) {
            value = reader.getAttributeValue(null, "val");
        }
        if (value == null) {
            value = reader.getAttributeValue(null, "id");
        }

        if (value != null) {
            if (value.matches(".*\\d.*")) {
                for (String id : value.split("\\s+")) {
                    person.addChild(Relative.from(makePersonKey(id)));
                }
            } else {
                person.addChild(Relative.from(makePersonKey(value)));
            }
        }

        for (reader.next(); reader.hasNext(); reader.next()) {
            int eventType = reader.getEventType();
            switch (eventType) {
                case XMLStreamConstants.START_ELEMENT:
                    PersonKey childKey;
                    Gender gender;
                    switch (reader.getLocalName()) {
                        case "son":
                            childKey = makePersonKey(readTagWithValue());
                            gender = Gender.MALE;
                            break;
                        case "daughter":
                            childKey = makePersonKey(readTagWithValue());
                            gender = Gender.FEMALE;
                            break;
                        case "child":
                            childKey = makePersonKey(readTagWithValue());
                            gender = null;
                            break;
                        default:
                            throw new RuntimeException("Invalid child.");
                    }
                    person.addChild(Relative.from(childKey, gender));
                    break;
                case XMLStreamConstants.END_ELEMENT:
                    return;
            }
        }
    }

    private void readParent(Person person) throws XMLStreamException {
        Gender gender;
        switch (reader.getLocalName()) {
            case "mother":
                gender = Gender.FEMALE;
                break;
            case "father":
                gender = Gender.MALE;
                break;
            case "parent":
                gender = null;
                break;
            default:
                throw new RuntimeException("Invalid spouse.");
        }

        PersonKey parentKey = makePersonKey(readTagWithValue());
        person.addParent(Relative.from(parentKey, gender));
    }

    private static PersonKey makePersonKey(String stringKey) {
        if (stringKey == null) {
            return null;
        }
        if (stringKey.matches(".*\\d.*")) {
            return new PersonKey.Id(stringKey);
        } else {
            return new PersonKey.FullName(stringKey);
        }
    }

    private String readTagWithValue() throws XMLStreamException {
        String value = reader.getAttributeValue(null, "value");

        if (value == null) {
            value = reader.getAttributeValue(null, "val");
        }

        if (value == null) {
            value = reader.getAttributeValue(null, "id");
        }

        String elementText = reader.getElementText();
        if (value == null) {
            value = elementText;
        }

        if (value != null) {
            value = value.strip();
        }
        if ("UNKNOWN".equals(value) || "NONE".equals(value)) {
            value = null;
        }
        if (value != null && value.isEmpty()) {
            value = null;
        }

        return value;
    }
}
