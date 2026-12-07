package ru.nsu.aeliseev2.taskx1;

import java.util.*;
import java.util.stream.Collectors;

public class PeopleDatabase {
    private final Map<PersonKey.Id, Person> people = new HashMap<>();
    private final List<Person> idLessPeople = new ArrayList<>();

    public Collection<Person> getPeople() {
        return people.values();
    }

    public Person getPerson(PersonKey key) {
        if (key instanceof PersonKey.Id) {
            return people.get(key);
        } else if (key instanceof PersonKey.FullName) {
            Optional<Person> match = people.values().stream().filter(p -> key.equals(p.fullName)).findFirst();
            if (match.isPresent()) {
                return match.get();
            }
        }
        return null;
    }

    public void addInfo(Person entry) {
        PersonKey.Id key = entry.id;

        if (key != null) {
            Person person = get(key);
            person.merge(entry);
        } else {
            idLessPeople.add(entry);
        }
    }

    public void normalize() {
        tryMergeByName();
        tryMergeBySiblings();
        tryMergeByChildren();
        tryMergeBySpouse();
        normalizeRelatives();
    }

    public ValidationResult validate() {
        long childrenMismatch = 0;
        long siblingsMismatch = 0;
        long genderMismatch = 0;
        long tooManyParents = 0;

        for (Person person : getPeople()) {
            if (person.childrenNumber != null && person.children.size() != person.childrenNumber) {
                childrenMismatch += 1;
            }
            if (person.siblingsNumber != null && person.siblings.size() != person.siblingsNumber) {
                siblingsMismatch += 1;
            }
            if (genderMismatch(person.spouse)) {
                genderMismatch += 1;
            }
            for (Relative sibling : person.siblings) {
                if (genderMismatch(sibling)) {
                    genderMismatch += 1;
                }
            }
            for (Relative child : person.children) {
                if (genderMismatch(child)) {
                    genderMismatch += 1;
                }
            }
            for (Relative parent : person.parents) {
                if (genderMismatch(parent)) {
                    genderMismatch += 1;
                }
            }
            if (person.parents.size() > 2) {
                tooManyParents += 1;
            }
        }

        return new ValidationResult(childrenMismatch, siblingsMismatch, genderMismatch, tooManyParents);
    }

    private void tryMergeByName() {
        var nameCounts = people.values().stream()
                .collect(Collectors.groupingBy(p -> p.fullName, Collectors.counting()));
        var peopleWithoutNamesakes = idLessPeople.stream()
                .filter(p -> nameCounts.get(p.fullName) == 1).toList();
        idLessPeople.removeAll(peopleWithoutNamesakes);
        for (Person person : peopleWithoutNamesakes) {
            Optional<Person> personInMap = people.values().parallelStream()
                    .filter(p -> person.fullName.equals(p.fullName)).findFirst();
            personInMap.ifPresent(value -> value.merge(person));
        }
    }

    private void tryMergeBySiblings() {
        var mergePairs = idLessPeople.stream()
                .map(person -> {
                    List<Person> matches = people.values().parallelStream()
                            .filter(p -> person.fullName.equals(p.fullName))
                            .filter(p -> {
                                HashSet<Relative> intersect = new HashSet<>(person.siblings);
                                intersect.retainAll(p.siblings);
                                return !intersect.isEmpty();
                            }).toList();
                    return Map.entry(person, matches);
                })
                .filter(pair -> pair.getValue().size() == 1)
                .map(pair -> Map.entry(pair.getKey(), pair.getValue().getFirst()))
                .toList();
        for (var pair : mergePairs) {
            idLessPeople.remove(pair.getKey());
            pair.getValue().merge(pair.getKey());
        }
    }

    private void tryMergeByChildren() {
        var mergePairs = idLessPeople.stream()
                .map(person -> {
                    List<Person> matches = people.values().parallelStream()
                            .filter(p -> person.fullName.equals(p.fullName))
                            .filter(p -> {
                                HashSet<Relative> intersect = new HashSet<>(person.children);
                                intersect.retainAll(p.children);
                                return !intersect.isEmpty();
                            }).toList();
                    return Map.entry(person, matches);
                })
                .filter(pair -> pair.getValue().size() == 1)
                .map(pair -> Map.entry(pair.getKey(), pair.getValue().getFirst()))
                .toList();
        for (var pair : mergePairs) {
            idLessPeople.remove(pair.getKey());
            pair.getValue().merge(pair.getKey());
        }
    }

    private void tryMergeBySpouse() {
        var mergePairs = idLessPeople.stream()
                .map(person -> {
                    List<Person> matches = people.values().parallelStream()
                            .filter(p -> person.fullName.equals(p.fullName))
                            .filter(p -> p.spouse != null && p.spouse.equals(person.spouse)).toList();
                    return Map.entry(person, matches);
                })
                .filter(pair -> pair.getValue().size() == 1)
                .map(pair -> Map.entry(pair.getKey(), pair.getValue().getFirst()))
                .toList();
        for (var pair : mergePairs) {
            idLessPeople.remove(pair.getKey());
            pair.getValue().merge(pair.getKey());
        }
    }

    private void normalizeRelatives() {
        for (Person person : people.values()) {
            person.spouse = tryNormalizeRelative(person.spouse);
            person.parents = person.parents.stream().map(this::tryNormalizeRelative).collect(Collectors.toSet());
            person.siblings = person.siblings.stream().map(this::tryNormalizeRelative).collect(Collectors.toSet());
            person.children = person.children.stream().map(this::tryNormalizeRelative).collect(Collectors.toSet());
        }
    }

    private Person get(PersonKey.Id key) {
        people.putIfAbsent(key, new Person(key));
        return people.get(key);
    }

    private Relative tryNormalizeRelative(Relative relative) {
        if (relative == null) {
            return null;
        }
        PersonKey key = tryNormalizeKey(relative.key());
        if (!(key instanceof PersonKey.Id)) {
            return relative;
        }
        Person person = people.get(key);
        if (relative.gender() != null) {
            person.setGender(relative.gender());
            return new Relative(key, relative.gender());
        }
        return new Relative(key, person.gender);
    }

    private PersonKey tryNormalizeKey(PersonKey key) {
        if (key instanceof PersonKey.Id) {
            return key;
        }
        if (key instanceof PersonKey.FullName) {
            List<Person> matches = people.values().parallelStream().filter(p -> key.equals(p.fullName)).toList();
            if (matches.size() == 1) {
                return matches.getFirst().id;
            }
        }
        return key;
    }

    private boolean genderMismatch(Relative relative) {
        if (relative == null) {
            return false;
        }
        if (relative.gender() == null) {
            return false;
        }
        if (relative.key() instanceof PersonKey.FullName) {
            return false;
        }
        Person person = people.get((PersonKey.Id) relative.key());
        if (person.gender == null) {
            return false;
        }
        return !person.gender.equals(relative.gender());
    }
}
