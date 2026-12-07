package ru.nsu.aeliseev2.taskx1;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.util.HashSet;

public class PeopleWriter implements AutoCloseable {
    private final XMLStreamWriter writer;
    private final PeopleDatabase database;

    public PeopleWriter(XMLStreamWriter writer, PeopleDatabase database) {
        this.writer = writer;
        this.database = database;
    }

    public void writeAll() throws XMLStreamException {
        writer.writeStartElement("people");
        HashSet<Person> people = new HashSet<>(database.getPeople());
        writer.writeAttribute("count", String.valueOf(people.size()));
        writer.writeCharacters("\n");
        for (Person person : people) {
            writePerson(person);
        }
        writer.writeEndElement();
    }

    private void writePerson(Person person) throws XMLStreamException {
        writer.writeCharacters("\t");
        writer.writeStartElement("person");
        if (person.id != null) {
            writer.writeAttribute("id", person.id.value());
            writer.writeCharacters("\n");
        }
        if (person.firstName != null) {
            writer.writeCharacters("\t\t");
            writer.writeStartElement("first-name");
            writer.writeCharacters(person.firstName);
            writer.writeEndElement();
            writer.writeCharacters("\n");
        }
        if (person.lastName != null) {
            writer.writeCharacters("\t\t");
            writer.writeStartElement("last-name");
            writer.writeCharacters(person.lastName);
            writer.writeEndElement();
            writer.writeCharacters("\n");
        }
        if (person.gender != null) {
            writer.writeCharacters("\t\t");
            writer.writeStartElement("gender");
            if (person.gender == Gender.MALE) {
                writer.writeCharacters("male");
            } else {
                writer.writeCharacters("female");
            }
            writer.writeEndElement();
            writer.writeCharacters("\n");
        }
        if (person.spouse != null) {
            Gender spouseGender = person.spouse.gender();

            writer.writeCharacters("\t\t");
            if (spouseGender == Gender.MALE) {
                writer.writeStartElement("husband");
            } else if (spouseGender == Gender.FEMALE) {
                writer.writeStartElement("wife");
            } else {
                writer.writeStartElement("spouse");
            }
            writer.writeCharacters(person.spouse.key().toString());
            writer.writeEndElement();
            writer.writeCharacters("\n");
        }
        if (!person.parents.isEmpty()) {
            writer.writeCharacters("\t\t");
            writer.writeStartElement("parents");
            if (person.parents.size() > 2) {
                return;
            }
            for (Relative parent : person.parents) {
                Gender parentGender = parent.gender();
                if (parentGender == Gender.MALE) {
                    writer.writeStartElement("father");
                } else if (parentGender == Gender.FEMALE) {
                    writer.writeStartElement("mother");
                } else {
                    writer.writeStartElement("parent");
                }
                writer.writeCharacters(parent.key().toString());
                writer.writeEndElement();
            }
            writer.writeEndElement();
            writer.writeCharacters("\n");
        }
        if (!person.siblings.isEmpty()) {
            writer.writeCharacters("\t\t");
            writer.writeStartElement("siblings");
            for (Relative sibling : person.siblings) {
                Gender siblingGender = sibling.gender();
                if (siblingGender == Gender.MALE) {
                    writer.writeStartElement("brother");
                } else if (siblingGender == Gender.FEMALE) {
                    writer.writeStartElement("sister");
                } else {
                    writer.writeStartElement("sibling");
                }
                writer.writeCharacters(sibling.key().toString());
                writer.writeEndElement();
            }
            writer.writeEndElement();
            writer.writeCharacters("\n");
        }
        if (!person.children.isEmpty()) {
            writer.writeCharacters("\t\t");
            writer.writeStartElement("children");
            for (Relative child : person.children) {
                Gender childGender = child.gender();
                if (childGender == Gender.MALE) {
                    writer.writeStartElement("son");
                } else if (childGender == Gender.FEMALE) {
                    writer.writeStartElement("daughter");
                } else {
                    writer.writeStartElement("child");
                }
                writer.writeCharacters(child.key().toString());
                writer.writeEndElement();
            }
            writer.writeEndElement();
            writer.writeCharacters("\n");
        }
        writer.writeCharacters("\t");
        writer.writeEndElement();
        writer.writeCharacters("\n");
    }

    @Override
    public void close() throws Exception {
        writer.close();
    }
}
