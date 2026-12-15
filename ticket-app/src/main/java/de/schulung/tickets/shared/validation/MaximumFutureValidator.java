package de.schulung.tickets.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class MaximumFutureValidator implements ConstraintValidator<MaximumFuture, LocalDate> {

  private MaximumFuture constraint;

  @Override
  public void initialize(MaximumFuture constraint) {
    this.constraint = constraint;
  }

  @Override
  public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
    if (value == null) {
      return true; // whether a value is required, @NotNull decides
    }
    LocalDate latest = LocalDate.now().plus(constraint.value(), constraint.unit());
    return !value.isAfter(latest);
  }
}
