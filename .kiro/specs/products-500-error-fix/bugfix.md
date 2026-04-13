# Bugfix Requirements Document

## Introduction

The GET /products endpoint returns a 500 Internal Server Error when attempting to map Product entities to ProductResponseDTO objects. The Hibernate query executes successfully and retrieves valid database rows, but the error occurs during DTO mapping or serialization. The root cause is NullPointerException thrown by unsafe operations on nullable fields during the mapping process, specifically when calling methods on null price values or accessing null collections.

## Bug Analysis

### Current Behavior (Defect)

1.1 WHEN a Product entity has a null price field THEN the system crashes with NullPointerException during calculateFinalPrice() execution

1.2 WHEN ProductMapper.toResponseDTO() is called on a product with null price THEN the system throws NullPointerException and returns HTTP 500

1.3 WHEN a Product entity has null images field THEN the system may fail during serialization or collection operations

### Expected Behavior (Correct)

2.1 WHEN a Product entity has a null price field THEN the system SHALL return a safe default value (BigDecimal.ZERO) from calculateFinalPrice() without crashing

2.2 WHEN ProductMapper.toResponseDTO() is called on a product with null price THEN the system SHALL successfully map the product to DTO with safe default values and return HTTP 200

2.3 WHEN a Product entity has null images field THEN the system SHALL return an empty list without throwing exceptions

### Unchanged Behavior (Regression Prevention)

3.1 WHEN a Product entity has valid non-null price and discountPercentage THEN the system SHALL CONTINUE TO calculate final price correctly using the discount formula

3.2 WHEN a Product entity has valid flash sale dates THEN the system SHALL CONTINUE TO determine flash sale status correctly based on current time

3.3 WHEN a Product entity has valid images list THEN the system SHALL CONTINUE TO return the images list unchanged

3.4 WHEN ProductMapper.toResponseDTO() is called on a fully valid product THEN the system SHALL CONTINUE TO map all fields correctly to the DTO
