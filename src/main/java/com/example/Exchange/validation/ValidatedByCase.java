package com.example.Exchange.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidatedByCase implements ConstraintValidator<UpperCase, String> {

	@Override
	public boolean isValid(String value,ConstraintValidatorContext context) { 
		if(value==null)
			return false;
	
  return value.matches("[A-Z]{6}");
}
}
