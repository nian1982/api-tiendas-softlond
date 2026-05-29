package co.com.base.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class BaseUseCaseTest {

    private final BaseUseCase baseUseCase = new BaseUseCase() {};

    @Test
    @DisplayName("Should throw exception when object is null in validateNotNull")
    void validateNotNull_ShouldThrowException_WhenObjectIsNull() {
        assertThrows(IllegalArgumentException.class, () -> 
            baseUseCase.validateNotNull(null, "Object cannot be null"));
    }

    @Test
    @DisplayName("Should not throw exception when object is not null in validateNotNull")
    void validateNotNull_ShouldNotThrowException_WhenObjectIsNotNull() {
        assertDoesNotThrow(() -> 
            baseUseCase.validateNotNull("test", "Object cannot be null"));
    }

    @Test
    @DisplayName("Should throw exception when string is null in validateNotEmpty")
    void validateNotEmpty_ShouldThrowException_WhenStringIsNull() {
        assertThrows(IllegalArgumentException.class, () -> 
            baseUseCase.validateNotEmpty(null, "String cannot be empty"));
    }

    @Test
    @DisplayName("Should throw exception when string is empty in validateNotEmpty")
    void validateNotEmpty_ShouldThrowException_WhenStringIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> 
            baseUseCase.validateNotEmpty("", "String cannot be empty"));
    }

    @Test
    @DisplayName("Should throw exception when string is blank in validateNotEmpty")
    void validateNotEmpty_ShouldThrowException_WhenStringIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> 
            baseUseCase.validateNotEmpty("   ", "String cannot be empty"));
    }

    @Test
    @DisplayName("Should not throw exception when string is not empty in validateNotEmpty")
    void validateNotEmpty_ShouldNotThrowException_WhenStringIsNotEmpty() {
        assertDoesNotThrow(() -> 
            baseUseCase.validateNotEmpty("test", "String cannot be empty"));
    }

    @Test
    @DisplayName("Should throw exception when condition is false in validate")
    void validate_ShouldThrowException_WhenConditionIsFalse() {
        assertThrows(IllegalArgumentException.class, () -> 
            baseUseCase.validate(false, "Condition must be true"));
    }

    @Test
    @DisplayName("Should not throw exception when condition is true in validate")
    void validate_ShouldNotThrowException_WhenConditionIsTrue() {
        assertDoesNotThrow(() -> 
            baseUseCase.validate(true, "Condition must be true"));
    }
}
