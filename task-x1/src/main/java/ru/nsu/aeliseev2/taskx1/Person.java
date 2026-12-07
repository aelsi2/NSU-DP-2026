package ru.nsu.aeliseev2.taskx1;

import java.util.HashSet;
import java.util.Set;

public class Person {
    public PersonKey.Id id = null;
    public PersonKey.FullName fullName = null;
    public String firstName = null;
    public String lastName = null;
    public Gender gender = null;
    public Relative spouse = null;
    public Integer siblingsNumber = null;
    public Integer childrenNumber = null;
    public Set<Relative> siblings = new HashSet<>();
    public Set<Relative> children = new HashSet<>();
    public Set<Relative> parents = new HashSet<>();

    public Person() {
    }

    public Person(PersonKey key) {
        if (key instanceof PersonKey.Id) {
            id = (PersonKey.Id) key;
        }
        if (key instanceof PersonKey.FullName) {
            fullName = (PersonKey.FullName) key;
        }
    }

    public void merge(Person other) {
        setId(other.id);
        setFullName(other.fullName);
        setFirstName(other.firstName);
        setLastName(other.lastName);
        setGender(other.gender);
        setSiblingsNumber(other.siblingsNumber);
        setChildrenNumber(other.childrenNumber);
        addSpouse(other.spouse);
        for (Relative relative : other.siblings) {
            addSibling(relative);
        }
        for (Relative relative : other.children) {
            addChild(relative);
        }
        for (Relative relative : other.parents) {
            addParent(relative);
        }
    }

    public void setId(PersonKey.Id key) {
        if (this.id != null || key == null) {
            return;
        }
        id = key;
    }

    public void setFullName(PersonKey.FullName key) {
        if (this.fullName != null || key == null) {
            return;
        }
        fullName = key;
        setFirstName(key.firstName());
        setLastName(key.lastName());
    }

    public void setFirstName(String firstName) {
        if (this.firstName != null || firstName == null) {
            return;
        }
        this.firstName = firstName;
        if (this.lastName != null && fullName == null) {
            fullName = new PersonKey.FullName(firstName, lastName);
        }
    }

    public void setLastName(String lastName) {
        if (this.lastName != null || lastName == null) {
            return;
        }
        this.lastName = lastName;
        if (this.firstName != null && fullName == null) {
            fullName = new PersonKey.FullName(firstName, lastName);
        }
    }

    public void setGender(Gender gender) {
        if (this.gender != null || gender == null) {
            return;
        }
        this.gender = gender;
    }

    public void setSiblingsNumber(Integer siblingsNumber) {
        if (this.siblingsNumber != null || siblingsNumber == null) {
            return;
        }
        this.siblingsNumber = siblingsNumber;
    }

    public void setChildrenNumber(Integer childrenNumber) {
        if (this.childrenNumber != null || childrenNumber == null) {
            return;
        }
        this.childrenNumber = childrenNumber;
    }

    public void addSpouse(Relative relative) {
        if (this.spouse != null || relative == null) {
            return;
        }
        this.spouse = relative;
    }

    public void addChild(Relative relative) {
        if (relative == null) {
            return;
        }
        this.children.add(relative);
    }

    public void addParent(Relative relative) {
        if (relative == null) {
            return;
        }
        this.parents.add(relative);
    }

    public void addSibling(Relative relative) {
        if (relative == null) {
            return;
        }
        this.siblings.add(relative);
    }
}
