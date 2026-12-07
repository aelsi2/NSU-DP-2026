package ru.nsu.aeliseev2.taskx1;

import javax.xml.stream.*;
import java.io.FileInputStream;

public class Application {
    private Application() {
    }

    public static void main(String[] args) throws Exception {
        //try {
            System.setIn(new FileInputStream("people.xml"));
            PeopleDatabase database = new PeopleDatabase();
            XMLInputFactory inputFactory = XMLInputFactory.newInstance();
            XMLOutputFactory outputFactory = XMLOutputFactory.newInstance();
            XMLStreamReader reader = inputFactory.createXMLStreamReader(System.in);
            try (PeopleReader peopleReader = new PeopleReader(reader, database)) {
                peopleReader.readAll();
            }
            database.normalize();
            XMLStreamWriter writer = outputFactory.createXMLStreamWriter(System.out);
            try (PeopleWriter peopleWriter = new PeopleWriter(writer, database)) {
                peopleWriter.writeAll();
            }
            System.err.println(database.validate());
        //} catch (XMLStreamException exception) {
        //    System.err.println("Error while reading XML stream: " + exception);
        //} catch (Exception exception) {
        //    System.err.println("Error: " + exception);
        //}
    }
}
