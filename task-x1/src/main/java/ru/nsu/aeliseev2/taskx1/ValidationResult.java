package ru.nsu.aeliseev2.taskx1;

public record ValidationResult(long childrenCountMismatches, long siblingCountMismatches, long genderMismatches,
                               long tooManyParents) {
}
